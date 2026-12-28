package app.aqua.extension.zalo.backup;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Looper;
import android.widget.Toast;

import java.text.DateFormat;
import java.util.Date;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** Local connectivity and authorization status, not a photo upload receipt. */
public final class DriveConnection {
    static final int OK = 1, CONSENT = 2, ERROR = 3, OFFLINE = 4;
    private static final int UNKNOWN = -1;
    private DriveConnection() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("aqua_drive_connection", Context.MODE_PRIVATE);
    }

    public static int mode(Context c) {
        if (c == null) return 0;
        try {
            int value = prefs(c).getInt("provider", 0);
            return value == 1 || value == 2 ? value : 0;
        } catch (RuntimeException ignored) {
            return 0;
        }
    }

    public static void select(Context c, int value, boolean vi) {
        if (value < 0 || value > 2 || mode(c) == value) return;
        prefs(c).edit().putInt("provider", value).apply();
        boolean missing = ZaloMicroGSupport.availablePackage(c) == null;
        String message = missing
            ? (vi ? "Bản microG đã chọn chưa cài hoặc đang tắt. Hãy bật hoặc chọn lại."
                  : "Selected microG is missing or disabled. Enable it or change the selection.")
            : (vi ? "Hãy chọn lại tài khoản Google trong Sao lưu và khôi phục của Zalo."
                  : "Select your Google account again in Zalo Backup and Restore.");
        Toast.makeText(c, message, Toast.LENGTH_LONG).show();
    }

    private static boolean validated(NetworkCapabilities caps) {
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    static int network(Context c) {
        if (c == null || Build.VERSION.SDK_INT < 23) return UNKNOWN;
        try {
            ConnectivityManager cm = c.getSystemService(ConnectivityManager.class);
            if (cm == null) return UNKNOWN;
            Network active = cm.getActiveNetwork();
            return active != null && validated(cm.getNetworkCapabilities(active)) ? OK : OFFLINE;
        } catch (RuntimeException unavailable) {
            return UNKNOWN;
        }
    }

    // Only called from an existing background refresh. Do not start a second
    // backup, or retain a listener once the bounded wait is over.
    static boolean waitForRetry(Context c, long delay) throws InterruptedException {
        if (Looper.myLooper() == Looper.getMainLooper()) return false;
        Thread.sleep(delay);
        if (network(c) != OFFLINE) return true;
        if (Build.VERSION.SDK_INT < 24) return false;
        CountDownLatch online = new CountDownLatch(1);
        ConnectivityManager.NetworkCallback callback = new ConnectivityManager.NetworkCallback() {
            @Override public void onCapabilitiesChanged(Network network, NetworkCapabilities caps) {
                if (validated(caps)) online.countDown();
            }
        };
        ConnectivityManager cm = null;
        boolean registered = false;
        try {
            cm = c.getSystemService(ConnectivityManager.class);
            if (cm == null) return false;
            cm.registerDefaultNetworkCallback(callback);
            registered = true;
            if (network(c) == OFFLINE) online.await(12, TimeUnit.SECONDS);
        } catch (RuntimeException ignored) {
            // A denied network permission should not affect the normal retry path.
        } finally {
            if (registered) {
                try { cm.unregisterNetworkCallback(callback); } catch (RuntimeException ignored) {}
            }
        }
        return network(c) != OFFLINE;
    }

    static void record(Context c, String provider, int status) {
        if (c == null || provider == null) return;
        try {
            if (status == ERROR && network(c) == OFFLINE) status = OFFLINE;
            long now = System.currentTimeMillis();
            SharedPreferences.Editor edit = prefs(c).edit().putInt(provider + ".status", status)
                .putLong(provider + ".attempt", now);
            if (status == OK) edit.putLong(provider + ".ok", now);
            edit.apply();
        } catch (RuntimeException ignored) {
            // Diagnostics must never break an ongoing backup.
        }
    }

    private static String time(long value, boolean vi) {
        return value == 0 ? (vi ? "Chưa ghi nhận" : "Not recorded")
            : DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM).format(new Date(value));
    }

    public static void show(Activity a, boolean vi) {
        show(a, vi, null, null);
    }

    static void show(Activity a, boolean vi, String pending, android.widget.TextView label) {
        String provider = ZaloMicroGSupport.availablePackage(a);
        int net = network(a);
        String internet = net == OK ? (vi ? "Đã kết nối Internet" : "Internet available")
            : net == OFFLINE ? (vi ? "Chưa có Internet" : "Offline")
            : (vi ? "Chưa xác định được mạng" : "Network status unavailable");
        String body = internet + "\n\n";
        if (provider == null) {
            body += vi ? "Không tìm thấy microG đang bật. Kiểm tra lựa chọn microG trong Aqua Settings."
                : "No enabled microG found. Check the selection in Aqua Settings.";
        } else {
            SharedPreferences p = prefs(a);
            int state = p.getInt(provider + ".status", 0);
            String status;
            switch (state) {
                case OK: status = vi ? "Xác thực thành công" : "Authorized"; break;
                case CONSENT: status = vi ? "Cần cấp quyền Google Drive trong Zalo" : "Drive consent needed in Zalo"; break;
                case OFFLINE: status = vi ? "Mất kết nối mạng" : "No Internet connection"; break;
                case ERROR: status = vi ? "Xác thực thất bại. Kiểm tra tài khoản và microG." : "Authorization failed. Check your account and microG."; break;
                default: status = vi ? "Chưa ghi nhận lần xác thực nào" : "No authorization recorded";
            }
            body += provider + "\n" + status + "\n"
                + (vi ? "Lần thử gần nhất: " : "Last attempt: ") + time(p.getLong(provider + ".attempt", 0), vi)
                + "\n" + (vi ? "Xác thực thành công gần nhất: " : "Last authorized: ")
                + time(p.getLong(provider + ".ok", 0), vi);
        }
        boolean manual = pending != null && label != null && provider != null && DriveTransfer.available();
        if (pending != null) {
            body = pending + "\n\n" + body;
            if (manual) {
                body += vi ? "\n\nZalo sao lưu chung tin nhắn và ảnh đủ điều kiện. Giữ hộp thoại mở để xem tiến độ và thử lại một lần nếu lỗi mạng."
                    : "\n\nZalo backs up messages and eligible photos together. Keep this dialog open for progress and one network retry.";
            } else if (provider != null) {
                body += vi ? "\n\nMở lại từ trang Sao lưu tin nhắn. Nếu vẫn thiếu nút, hãy dùng Sao lưu của Zalo."
                    : "\n\nReopen from message backup. If unavailable, use Zalo’s backup button.";
            }
        } else {
            body += vi ? "\n\nXem tiến độ sao lưu ảnh trong Sao lưu và khôi phục của Zalo."
                : "\n\nSee Zalo Backup and Restore for photo backup progress.";
        }
        AlertDialog.Builder dialog = new AlertDialog.Builder(a)
            .setTitle(vi ? "Trạng thái kết nối Drive" : "Drive connection status")
            .setMessage(body).setPositiveButton(vi ? "Đóng" : "Close", null);
        if (pending == null) {
            dialog.setNeutralButton(vi ? "Làm mới" : "Refresh", (d, which) -> show(a, vi));
        }
        if (pending != null) {
            dialog.setNegativeButton(vi ? "Chọn microG" : "Select microG", (d, which) ->
                new AlertDialog.Builder(a).setTitle("microG")
                    .setSingleChoiceItems(new String[]{vi ? "Tự động" : "Automatic", "Morphe MicroG 8+", "microG-RE 7.6"},
                        mode(a), (picker, choice) -> {
                            picker.dismiss();
                            select(a, choice, vi);
                        })
                    .setNegativeButton(vi ? "Hủy" : "Cancel", null).show());
        }
        if (manual) dialog.setNeutralButton(vi ? "Sao lưu ảnh ngay" : "Back up photos now", null);
        AlertDialog shown = dialog.show();
        if (manual) DriveTransfer.watch(shown, a, label, vi, body);
    }
}
