/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.media.AudioManager;
import android.net.Uri;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 100% clean-room KazeXor Universal Native Media Panel Bridge (including Morphe/ReVanced YTM),
 * Account Sheet Trimmer, Multi-Account Switcher, Map Data Backup/Restore Vault, Send-to-Car,
 * and Background Position Priority Engine.
 */
public final class MapsUniversalMediaAndAccountEngine {

    private static final String TAG_LIVE_MEDIA_CARD = "zaxor_maps_live_media_card";
    private static final String VAULT_FILE_NAME = "zaxor_maps_data_vault.json";

    public static final int PRIORITY_AUTO = 0;
    public static final int PRIORITY_HIGH_ACCURACY_GPS = 1;
    public static final int PRIORITY_BALANCED = 2;
    public static final int PRIORITY_BACKGROUND_KEEPALIVE = 3;

    private static final Set<String> KNOWN_MEDIA_PACKAGES = new HashSet<String>(Arrays.asList(
            "app.morphe.android.apps.youtube.music",
            "app.revanced.android.apps.youtube.music",
            "com.google.android.apps.youtube.music",
            "com.spotify.music",
            "com.apple.android.music",
            "com.aspiro.tidal",
            "com.maxmpz.audioplayer",
            "com.zing.mp3",
            "ht.nct"
    ));

    private static volatile boolean liveCardDismissedForSession = false;

    private MapsUniversalMediaAndAccountEngine() {}

    public static boolean isSupportedMediaPackage(String pkg) {
        if (pkg == null || pkg.trim().isEmpty()) return false;
        String clean = pkg.trim().toLowerCase(Locale.ROOT);
        return KNOWN_MEDIA_PACKAGES.contains(clean)
                || clean.contains("music")
                || clean.contains("spotify")
                || clean.contains("podcast")
                || clean.contains("audio");
    }

    public static String formatNowPlayingCard(String title, String artist, String sourceApp) {
        String t = title != null ? title.trim() : "";
        String a = artist != null ? artist.trim() : "";
        if (t.isEmpty() && a.isEmpty()) {
            return sourceApp != null && !sourceApp.isEmpty() ? "♪ " + sourceApp : "♪ Now Playing";
        }
        if (a.isEmpty()) return "♪ " + t;
        return "♪ " + t + " — " + a;
    }

    public static boolean shouldHideAccountSheetItem(String lowerText) {
        if (lowerText == null || lowerText.isEmpty()) return false;
        String s = lowerText.trim().toLowerCase(Locale.ROOT);
        return s.contains("your timeline") || s.contains("dòng thời gian của bạn")
                || s.contains("location sharing") || s.contains("chia sẻ vị trí")
                || s.contains("your profile") || s.contains("hồ sơ của bạn")
                || s.contains("manage your google account") || s.contains("quản lý tài khoản google")
                || s.contains("your data in maps") || s.contains("dữ liệu của bạn trong maps")
                || s.contains("add your business") || s.contains("thêm doanh nghiệp")
                || s.contains("help & feedback") || s.contains("trợ giúp và phản hồi");
    }

    public static int clampPositionPriority(int mode) {
        if (mode < PRIORITY_AUTO || mode > PRIORITY_BACKGROUND_KEEPALIVE) return PRIORITY_AUTO;
        return mode;
    }

    public static long resolveUpdateIntervalMs(int priorityMode) {
        switch (clampPositionPriority(priorityMode)) {
            case PRIORITY_HIGH_ACCURACY_GPS:
                return 500L;
            case PRIORITY_BALANCED:
                return 2500L;
            case PRIORITY_BACKGROUND_KEEPALIVE:
                return 1500L;
            default:
                return 1000L;
        }
    }

    public static float resolveMinDistanceM(int priorityMode) {
        switch (clampPositionPriority(priorityMode)) {
            case PRIORITY_HIGH_ACCURACY_GPS:
                return 0f;
            case PRIORITY_BALANCED:
                return 5f;
            case PRIORITY_BACKGROUND_KEEPALIVE:
                return 2f;
            default:
                return 1f;
        }
    }

    public static String positionPriorityLabel(int mode, boolean vi) {
        switch (clampPositionPriority(mode)) {
            case PRIORITY_HIGH_ACCURACY_GPS:
                return vi ? "Ưu tiên GPS chính xác cao (500ms)" : "High-Accuracy GPS Priority (500ms)";
            case PRIORITY_BALANCED:
                return vi ? "Cân bằng tiết kiệm pin (2.5s)" : "Balanced Power Priority (2.5s)";
            case PRIORITY_BACKGROUND_KEEPALIVE:
                return vi ? "Giữ vị trí nền liên tục (Background)" : "Continuous Background Location Keep-Alive";
            default:
                return vi ? "Tự động theo hệ thống" : "System Auto Priority";
        }
    }

    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        if (ZaxorMapsPrefs.isMasterPaused()) {
            removeLiveMediaCard(activity);
            return;
        }
        if (ZaxorMapsPrefs.universalMediaPanelPatched()
                && ZaxorMapsPrefs.UNIVERSAL_MEDIA_LIVE_CARD
                && !liveCardDismissedForSession) {
            attachLiveMediaCard(activity);
        } else {
            removeLiveMediaCard(activity);
        }
    }

    public static void onActivityPause(Activity activity) {
        if (activity == null) return;
        removeLiveMediaCard(activity);
    }

    public static void resetMediaCardDismissal() {
        liveCardDismissedForSession = false;
    }

    private static void attachLiveMediaCard(final Activity activity) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
            boolean musicActive = am != null && am.isMusicActive();
            if (!musicActive && !ZaxorMapsPrefs.FOLLOW_ANY_MEDIA_APP) {
                removeLiveMediaCard(activity);
                return;
            }
            removeLiveMediaCard(activity);

            LinearLayout card = new LinearLayout(activity);
            card.setTag(TAG_LIVE_MEDIA_CARD);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(activity, 10), dp(activity, 6), dp(activity, 8), dp(activity, 6));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xE0111827);
            bg.setCornerRadius(dp(activity, 16));
            bg.setStroke(dp(activity, 1), 0x9914B8A6);
            card.setBackground(bg);

            String label = MapsFloatingMediaStrip.hudSegment();
            if (label == null || label.trim().isEmpty()) {
                label = formatNowPlayingCard("", "", detectInstalledYtmLabel(activity));
            }
            TextView tv = new TextView(activity);
            tv.setText(label);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            tv.setTextColor(Color.WHITE);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tv.setMaxLines(1);
            card.addView(tv);

            TextView playPause = makeMediaBtn(activity, "⏯", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dispatchMediaKey(activity, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
                }
            });
            card.addView(playPause);

            TextView nextBtn = makeMediaBtn(activity, "⏭", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dispatchMediaKey(activity, KeyEvent.KEYCODE_MEDIA_NEXT);
                }
            });
            card.addView(nextBtn);

            if (ZaxorMapsPrefs.MEDIA_PANEL_CLOSABLE) {
                TextView closeBtn = makeMediaBtn(activity, "✕", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        liveCardDismissedForSession = true;
                        removeLiveMediaCard(activity);
                        ZaxorMapsPrefs.recordHit("media.panel_closed");
                    }
                });
                card.addView(closeBtn);
            }

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            lp.bottomMargin = dp(activity, 112);
            root.addView(card, lp);
            ZaxorMapsPrefs.recordHit("media.live_card_shown");
        } catch (Throwable ignored) {}
    }

    private static TextView makeMediaBtn(Context ctx, String symbol, View.OnClickListener listener) {
        TextView btn = new TextView(ctx);
        btn.setText(symbol);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        btn.setTextColor(0xFF99F6E4);
        btn.setPadding(dp(ctx, 8), dp(ctx, 2), dp(ctx, 6), dp(ctx, 2));
        btn.setOnClickListener(listener);
        return btn;
    }

    private static void dispatchMediaKey(Context ctx, int keyCode) {
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, keyCode));
            am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, keyCode));
            ZaxorMapsPrefs.recordHit("media.key_dispatched");
        } catch (Throwable ignored) {}
    }

    private static String detectInstalledYtmLabel(Context ctx) {
        PackageManager pm = ctx.getPackageManager();
        String[] pkgs = new String[]{
                "app.morphe.android.apps.youtube.music",
                "app.revanced.android.apps.youtube.music",
                "com.spotify.music"
        };
        for (String p : pkgs) {
            try {
                pm.getPackageInfo(p, 0);
                if (p.contains("morphe")) return "Morphe YTM";
                if (p.contains("revanced")) return "ReVanced YTM";
                return "Spotify";
            } catch (Throwable ignored) {}
        }
        return "Media";
    }

    private static void removeLiveMediaCard(Activity activity) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            View v = root.findViewWithTag(TAG_LIVE_MEDIA_CARD);
            if (v != null) root.removeView(v);
        } catch (Throwable ignored) {}
    }

    public static void showAccountSwitcherDialog(final Activity activity) {
        if (activity == null) return;
        final boolean vi = MapsI18n.isVietnamese(activity);
        List<String> names = new ArrayList<String>();
        try {
            AccountManager am = AccountManager.get(activity);
            Account[] accounts = am.getAccounts();
            if (accounts != null) {
                for (Account acc : accounts) {
                    if (acc != null && acc.type != null
                            && (acc.type.contains("google") || acc.type.contains("revanced") || acc.type.contains("morphe"))) {
                        names.add(acc.name + " (" + acc.type + ")");
                    }
                }
            }
        } catch (Throwable ignored) {}
        names.add(vi ? "+ Mở Cài đặt Tài khoản Thiết bị / MicroG" : "+ Open Device / MicroG Account Settings");

        final String[] arr = names.toArray(new String[0]);
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Chuyển đổi Tài khoản Google / MicroG" : "Google / MicroG Account Switcher")
                .setItems(arr, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        ZaxorMapsPrefs.recordHit("account.switcher_opened");
                        try {
                            Intent i = new Intent(Settings.ACTION_SYNC_SETTINGS);
                            activity.startActivity(i);
                        } catch (Throwable ignored) {}
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    public static void showMapDataVaultDialog(final Activity activity) {
        if (activity == null) return;
        final boolean vi = MapsI18n.isVietnamese(activity);
        String[] items = new String[]{
                vi ? "Sao lưu toàn bộ dữ liệu Maps X0R (Vault)" : "Backup Maps X0R Data Vault",
                vi ? "Khôi phục dữ liệu Maps X0R từ bản sao lưu" : "Restore Maps X0R Data Vault",
                vi ? "Gửi vị trí hiện tại sang Xe (Send to Car)" : "Send Current Location to Car"
        };
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Kho Dữ Liệu Bản Đồ & Send-to-Car" : "Map Data Vault & Send to Car")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            boolean ok = backupVault(activity);
                            Toast.makeText(activity, ok
                                    ? (vi ? "Đã sao lưu Map Data Vault thành công!" : "Map Data Vault backed up!")
                                    : (vi ? "Sao lưu thất bại" : "Backup failed"), Toast.LENGTH_SHORT).show();
                        } else if (which == 1) {
                            int restored = restoreVault(activity);
                            Toast.makeText(activity, restored >= 0
                                    ? (vi ? "Đã khôi phục " + restored + " thiết lập!" : "Restored " + restored + " settings!")
                                    : (vi ? "Chưa có bản sao lưu Vault nào" : "No Vault backup found"), Toast.LENGTH_SHORT).show();
                        } else {
                            sendCurrentLocationToCar(activity);
                        }
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    public static boolean backupVault(Context ctx) {
        if (ctx == null) return false;
        try {
            File dir = ctx.getExternalFilesDir("zaxor_vault");
            if (dir == null) dir = new File(ctx.getFilesDir(), "zaxor_vault");
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, VAULT_FILE_NAME);
            String payload = ZaxorMapsPrefs.exportSettingsJson(ctx);
            try (FileOutputStream fos = new FileOutputStream(out, false)) {
                fos.write(payload.getBytes(StandardCharsets.UTF_8));
                fos.flush();
            }
            ZaxorMapsPrefs.recordHit("vault.backup_ok");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static int restoreVault(Context ctx) {
        if (ctx == null) return -1;
        try {
            File dir = ctx.getExternalFilesDir("zaxor_vault");
            if (dir == null) dir = new File(ctx.getFilesDir(), "zaxor_vault");
            File in = new File(dir, VAULT_FILE_NAME);
            if (!in.isFile()) return -1;
            byte[] buf = new byte[(int) Math.min(in.length(), 65536L)];
            int read;
            try (FileInputStream fis = new FileInputStream(in)) {
                read = fis.read(buf);
            }
            if (read <= 0) return -1;
            int count = ZaxorMapsPrefs.importSettingsJson(ctx, new String(buf, 0, read, StandardCharsets.UTF_8));
            if (count >= 0) ZaxorMapsPrefs.recordHit("vault.restore_ok");
            return count;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    public static void sendCurrentLocationToCar(Activity activity) {
        if (activity == null) return;
        boolean vi = MapsI18n.isVietnamese(activity);
        Location loc = MapsLiveHud.resolveBestKnownLocation(activity);
        String geoUri = loc != null
                ? String.format(Locale.US, "google.navigation:q=%.6f,%.6f", loc.getLatitude(), loc.getLongitude())
                : "geo:0,0?q=Current+Location";
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_SUBJECT, "Send to Car — Maps X0R");
            send.putExtra(Intent.EXTRA_TEXT, geoUri);
            activity.startActivity(Intent.createChooser(send,
                    vi ? "Gửi lộ trình sang Xe / Head Unit" : "Send Destination to Car / Head Unit"));
            ZaxorMapsPrefs.recordHit("car.send_to_car");
        } catch (Throwable ignored) {}
    }

    public static void showPositionPriorityDialog(final Activity activity) {
        if (activity == null) return;
        final boolean vi = MapsI18n.isVietnamese(activity);
        String[] items = new String[]{
                positionPriorityLabel(PRIORITY_AUTO, vi),
                positionPriorityLabel(PRIORITY_HIGH_ACCURACY_GPS, vi),
                positionPriorityLabel(PRIORITY_BALANCED, vi),
                positionPriorityLabel(PRIORITY_BACKGROUND_KEEPALIVE, vi)
        };
        int cur = clampPositionPriority(ZaxorMapsPrefs.POSITION_PRIORITY_MODE);
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Độ ưu tiên định vị & Vị trí nền" : "Position Priority & Background Location")
                .setSingleChoiceItems(items, cur, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        ZaxorMapsPrefs.setInt(activity, ZaxorMapsPrefs.KEY_POSITION_PRIORITY_MODE, clampPositionPriority(which));
                        dialog.dismiss();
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
