package app.aqua.extension.zalo.backup;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Button;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

import app.aqua.extension.zalo.shared.ZaloEnv;

/** Foreground control for one user-requested Zalo backup. No files or credentials are handled here. */
public final class DriveTransfer {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static WeakReference<Object> presenter = new WeakReference<>(null);
    private static volatile Session active;

    private DriveTransfer() {}

    public static void attach(Object target) {
        presenter = new WeakReference<>(target);
    }

    static boolean available() {
        return presenter.get() != null;
    }

    // Called only after the native scheduler has started its worker and released its lock.
    public static void accepted() {
        Session s = active;
        if (s != null && s.requested) MAIN.post(() -> {
            if (s != active || s.observed) return;
            s.observed = true;
            s.message(s.vi ? "Zalo đã bắt đầu sao lưu. Đang chờ bước xử lý ảnh."
                : "Zalo started backup. Waiting for the photo stage.");
        });
    }

    public static void media(boolean enabled) {
        Session s = active;
        if (s != null && s.requested) s.update(enabled ? "Zalo đã chọn sao lưu ảnh" : "Zalo bỏ qua ảnh trong lần sao lưu này",
            enabled ? "Photos included" : "Zalo skipped photos for this backup");
    }

    public static void syncing() {
        Session s = active;
        if (s != null && s.requested) s.update("Đang đồng bộ ảnh với Drive", "Syncing photos with Drive");
    }

    public static void progress(int percent) {
        Session s = active;
        if (s == null || !s.requested || percent < 0 || percent > 100 || percent == s.percent) return;
        s.percent = percent;
        s.update("Đang tải gói ảnh lên Drive · " + percent + "%", "Uploading photo archive · " + percent + "%");
    }

    public static void returned() {
        Session s = active;
        if (s != null) MAIN.post(() -> {
            if (active != s || !s.requested) return;
            s.observed = true;
            MAIN.removeCallbacks(s.retry);
            s.message(s.vi ? "Đã kết thúc bước đồng bộ. Mở lại mục ảnh để kiểm tra số còn chờ."
                : "Sync step ended. Reopen photo backup to check the remaining count.");
        });
    }

    static String reason(int code, boolean vi) {
        switch (code) {
            case 2001: return vi ? "Chưa chọn tài khoản Drive" : "No Drive account selected";
            case 2002: return vi ? "Không thể xác thực Drive" : "Drive authorization failed";
            case 2003:
            case 2015: return vi ? "Cần cấp lại quyền Drive" : "Authorize Drive again";
            case 2006: return vi ? "Lỗi mạng khi xác thực Drive" : "Network error during authorization";
            case 2008: return vi ? "Thiết bị không đủ dung lượng" : "Device storage full";
            case 2010: return vi ? "Hết thời gian tải lên" : "Upload timed out";
            default: return vi ? "Lỗi đồng bộ ảnh" : "Photo sync error";
        }
    }

    public static void failure(int code) {
        Session s = active;
        if (s != null) MAIN.post(() -> {
            if (s != active || !s.requested) return;
            s.observed = true;
            s.message(reason(code, s.vi) + " (" + code + ")");
            if ((code == 2006 || code == 2010) && !s.retried) s.waitForNetwork(code);
        });
    }

    static void watch(AlertDialog dialog, Activity a, TextView label, boolean vi, String body) {
        Button button = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
        button.setOnClickListener(v -> {
            Object target = presenter.get();
            if (target == null || active != null) return;
            Session s = new Session(dialog, a, label, target, vi, body);
            active = s;
            button.setEnabled(false);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(false);
            dialog.setOnDismissListener(d -> s.close());
            MAIN.postDelayed(s.timeout, 15 * 60_000L);
            s.request();
        });
    }

    private static final class Session {
        final AlertDialog dialog;
        final Activity activity;
        final TextView label;
        final Object target;
        final boolean vi;
        final String body, user, provider;
        volatile int percent = -1;
        boolean retried;
        volatile boolean requested, observed;
        long deadline;
        final Runnable timeout = this::close;
        final Runnable checkStart = this::checkStart;

        void checkStart() {
            if (active != this || observed || !requested) return;
            message(vi ? "Chưa thấy Zalo bắt đầu sao lưu. Đóng hộp thoại để kiểm tra yêu cầu cấp quyền hoặc thiết lập của Zalo."
                : "Backup start not confirmed. Close this dialog to check for consent or setup prompts.");
        }

        Session(AlertDialog dialog, Activity activity, TextView label, Object target, boolean vi, String body) {
            this.dialog = dialog;
            this.activity = activity;
            this.label = label;
            this.target = target;
            this.vi = vi;
            this.body = body;
            user = ZaloEnv.currentAccount();
            provider = ZaloMicroGSupport.availablePackage(activity);
        }

        void close() {
            if (dialog.isShowing() && active == this) {
                message(vi ? "Đã dừng theo dõi. Kiểm tra lại tiến độ trong Zalo." : "Monitoring ended. Check Zalo for progress.");
            }
            MAIN.removeCallbacks(timeout);
            MAIN.removeCallbacks(checkStart);
            MAIN.removeCallbacks(retry);
            if (active == this) active = null;
        }

        void message(String text) {
            if (active == this && dialog.isShowing()) dialog.setMessage(text + "\n\n" + body);
        }

        void update(String vn, String en) {
            observed = true;
            MAIN.post(() -> message(vi ? vn : en));
        }

        boolean valid() {
            return dialog.isShowing() && dialog.getWindow() != null && dialog.getWindow().getDecorView().hasWindowFocus()
                && !activity.isFinishing() && !activity.isDestroyed() && label.isShown()
                && presenter.get() == target && user != null && !user.isEmpty() && user.equals(ZaloEnv.currentAccount())
                && provider != null && provider.equals(ZaloMicroGSupport.availablePackage(activity));
        }

        boolean busy() throws ReflectiveOperationException {
            Method m = target.getClass().getDeclaredMethod("O");
            m.setAccessible(true);
            return Boolean.TRUE.equals(m.invoke(target));
        }

        void request() {
            try {
                if (!valid()) {
                    message(vi ? "Kiểm tra tài khoản và microG rồi mở lại mục sao lưu." : "Check account and microG, then reopen backup.");
                    return;
                }
                if (busy()) {
                    message(vi ? "Zalo đang đồng bộ. Không khởi chạy thêm." : "Zalo is already syncing.");
                    return;
                }
                if (DriveConnection.network(activity) == DriveConnection.OFFLINE) {
                    if (!retried) waitForNetwork(0);
                    else message(vi ? "Chưa có Internet" : "Offline");
                    return;
                }
                // Same entry point and source as onClickBackupManual. Zalo retains all account and setup checks.
                Method start = target.getClass().getDeclaredMethod("W", int.class);
                start.setAccessible(true);
                percent = -1;
                observed = false;
                message(vi ? "Đang chờ Zalo xác nhận…" : "Waiting for Zalo to confirm…");
                requested = true;
                start.invoke(target, 8);
                MAIN.removeCallbacks(checkStart);
                MAIN.postDelayed(checkStart, 20_000L);
            } catch (ReflectiveOperationException | RuntimeException e) {
                requested = false;
                message(vi ? "Không khởi chạy được. Dùng nút Sao lưu gốc của Zalo." : "Cannot start. Use Zalo’s backup button.");
            }
        }

        void waitForNetwork(int code) {
            retried = true;
            MAIN.removeCallbacks(checkStart);
            deadline = SystemClock.elapsedRealtime() + 90_000L;
            message((code == 0 ? "" : reason(code, vi) + " (" + code + ")\n") + (vi ? "Chờ kết nối để thử lại một lần trong 90 giây" : "Waiting up to 90 seconds for one retry"));
            MAIN.postDelayed(retry, 5000);
        }

        final Runnable retry = new Runnable() {
            @Override public void run() {
                if (active != Session.this) return;
                try {
                    if (!valid() || SystemClock.elapsedRealtime() >= deadline) {
                        message(vi ? "Đã dừng chờ. Mở lại để thử thủ công." : "Stopped waiting. Reopen to retry manually.");
                        return;
                    }
                    if (DriveConnection.network(activity) != DriveConnection.OK || busy()) {
                        MAIN.postDelayed(this, 5000);
                        return;
                    }
                    request();
                } catch (ReflectiveOperationException | RuntimeException e) {
                    message(vi ? "Không thể thử lại tự động." : "Automatic retry unavailable.");
                }
            }
        };
    }
}
