/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.pm.PackageManager;
import android.os.Build;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;

/** Latest local operation only. No account IDs, input, filenames, exception text or persistence. */
final class SessionResults {
    enum Operation {
        AVATAR(DeviceTools.AV, "Avatar file", "Tệp ảnh đại diện"),
        COVER(DeviceTools.COVER, "Cover file", "Tệp ảnh bìa"),
        PHOTOS("lab901d_photos", "Selected photo files", "Các tệp ảnh đã chọn"),
        PDF("lab901d_pdf", "PDF file", "Tệp PDF"),
        ALERT(DeviceTools.WATCH, "Call alert request on phone", "Yêu cầu thông báo cuộc gọi trên điện thoại"),
        AUDIO(DeviceTools.AUDIO, "Speaker route request", "Yêu cầu chuyển sang loa ngoài");
        final String key, en, vi;
        Operation(String key, String en, String vi) { this.key = key; this.en = en; this.vi = vi; }
    }
    enum Result { UNTESTED, SAVED, PARTIAL, FAILED, BLOCKED, ACCEPTED }
    private static final EnumMap<Operation, Result> results = new EnumMap<>(Operation.class);
    static synchronized void record(Operation op, Result result) { results.put(op, result); }
    static synchronized Result latest(Operation op) { return results.getOrDefault(op, Result.UNTESTED); }
    static synchronized void clear() { results.clear(); }
    static Result files(int saved, int requested) {
        if (requested <= 0) return Result.UNTESTED;
        if (saved <= 0 || saved > requested) return Result.FAILED;
        return saved == requested ? Result.SAVED : Result.PARTIAL;
    }
    static boolean canNotify(NotificationManager manager) {
        if (manager == null || !manager.areNotificationsEnabled()) return false;
        NotificationChannel channel = manager.getNotificationChannel(DeviceTools.CHANNEL);
        return channel == null || channel.getImportance() != NotificationManager.IMPORTANCE_NONE;
    }
    static boolean hasBluetooth(Activity a) {
        return Build.VERSION.SDK_INT < 31 || a.checkSelfPermission("android.permission.BLUETOOTH_CONNECT")
            == PackageManager.PERMISSION_GRANTED;
    }
    private static String description(Activity a, Result result) {
        return switch (result) {
            case UNTESTED -> label(a, "Not tested", "Chưa thử");
            case SAVED -> label(a, "Saved", "Đã lưu");
            case PARTIAL -> label(a, "Some files saved", "Đã lưu một phần");
            case FAILED -> label(a, "Failed", "Thất bại");
            case BLOCKED -> label(a, "Blocked", "Bị chặn");
            case ACCEPTED -> label(a, "Request accepted by Android", "Android đã nhận yêu cầu");
        };
    }
    static boolean available() {
        for (Operation op : Operation.values()) if (Wave901.available(op.key)) return true;
        return false;
    }
    static void show(Activity a) {
        List<String> rows = new ArrayList<>();
        for (Operation op : Operation.values()) {
            if (!Wave901.available(op.key)) continue;
            String current = Wave901.on(a, op.key) ? label(a, "On", "Bật") : label(a, "Off or paused", "Tắt hoặc tạm dừng");
            try {
                if (op == Operation.ALERT && !canNotify(a.getSystemService(NotificationManager.class)))
                    current += label(a, " · notifications blocked", " · thông báo bị chặn");
                if (op == Operation.AUDIO && !hasBluetooth(a))
                    current += label(a, " · Bluetooth permission missing", " · thiếu quyền Bluetooth");
            } catch (RuntimeException unavailable) {
                current += label(a, " · permission unknown", " · chưa rõ quyền");
            }
            rows.add(label(a, op.en, op.vi) + " · " + current + "\n" + label(a, "Last attempt", "Lần thử gần nhất")
                + " — " + description(a, latest(op)));
        }
        if (rows.isEmpty()) return;
        String intro = label(a, "This process only. Watch delivery and audible playback require manual checks.",
            "Chỉ trong phiên này. Cần tự kiểm tra đồng hồ nhận báo và âm thanh thực tế.");
        new AlertDialog.Builder(a).setTitle(label(a, "Session results", "Kết quả trong phiên"))
            .setMessage(intro + "\n\n" + String.join("\n\n", rows)).setPositiveButton(android.R.string.ok, null)
            .setNeutralButton(label(a, "Clear results", "Xóa kết quả"), (d, i) -> clear()).show();
    }
}
