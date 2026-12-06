package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.Bundle;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;
import android.widget.TextView;
import java.lang.ref.WeakReference;

/** Noninteractive status for a Bakusai thread or thread-list request. */
final class BakusaiReadProgress implements AutoCloseable {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static BakusaiReadProgress visible;

    private final Runnable tick = this::render;
    private final boolean paced;
    private final String authority;
    private final String path;
    private final boolean boardList;

    BakusaiReadProgress(String authority, String board, String thread, boolean paced) {
        this.authority = authority;
        boardList = thread == null;
        path = boardList ? "/" + board + "/" : "/test/read.cgi/" + board + "/" + thread + "/";
        this.paced = paced;
    }
    private volatile long estimatedEnd;
    private volatile boolean closed;
    private WeakReference<Activity> owner;
    private PopupWindow popup;
    private TextView label;

    void start() {
        // Avoid flashing the banner when the first list page is available immediately.
        MAIN.postDelayed(tick, 500);
    }

    void remaining(int pages) {
        if (pages <= 0 || closed) return;
        waiting(pages * SiteBoardGateway.BAKUSAI_READ_INTERVAL_MS);
    }

    void waiting(long delay) {
        if (delay <= 0 || closed) return;
        estimatedEnd = SystemClock.elapsedRealtime() + delay;
        MAIN.removeCallbacks(tick);
        MAIN.post(tick);
    }

    private void render() {
        if (closed) return;
        Activity activity = Haiagaru.toolbarActivity(null);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || owner != null && owner.get() != activity || !showsRequest(activity)) {
            close();
            return;
        }
        if (popup == null && !activity.hasWindowFocus()) {
            MAIN.postDelayed(tick, 500);
            return;
        }
        long seconds = Math.max(0, (estimatedEnd - SystemClock.elapsedRealtime() + 999) / 1000);
        String status = seconds == 0 ? "取得中…" : "残り約 " + seconds + " 秒";
        if (popup == null) {
            if (visible != null && visible != this) visible.close();
            owner = new WeakReference<>(activity);
            label = new TextView(activity);
            label.setTextColor(0xfff5f5f5);
            label.setTextSize(14);
            label.setGravity(Gravity.CENTER);
            label.setPadding(dp(activity, 16), dp(activity, 10), dp(activity, 16), dp(activity, 10));
            GradientDrawable background = new GradientDrawable();
            background.setColor(0xf2323232);
            background.setCornerRadius(dp(activity, 10));
            label.setBackground(background);
            popup = new PopupWindow(label, ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, false);
            popup.setTouchable(false);
            popup.setElevation(dp(activity, 4));
            View anchor = activity.getWindow().getDecorView();
            try {
                label.setText(message(status));
                popup.showAtLocation(anchor, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, dp(activity, 64));
                visible = this;
            } catch (RuntimeException unavailable) {
                dismiss();
                return;
            }
        } else {
            label.setText(message(status));
        }
        MAIN.postDelayed(tick, 1000);
    }

    private boolean showsRequest(Activity activity) {
        String screen = activity.getClass().getName();
        if (screen.equals(boardList ? "jp.syoboi.a2chMate.activity.ThreadListActivity"
                : "jp.syoboi.a2chMate.activity.ResListActivity")) {
            return activity.getIntent() != null && (matches(activity.getIntent().getData())
                    || matches(activity.getIntent().getExtras()));
        }
        if (!screen.equals("jp.syoboi.a2chMate.activity.TabletHomeActivity")) return false;
        try {
            String version = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionName;
            String member = version.contains("191") ? "c" : version.contains("226") ? "b" : "d";
            for (Object page : NativeToolTabs.openPages(activity)) {
                Object fragment = NativeFields.find(page.getClass(), member).get(page);
                if (fragment == null || boardList != DeleteReadThreads.boardList(fragment)) continue;
                View root = (View) fragment.getClass().getMethod("getView").invoke(fragment);
                if (root == null || !root.isShown() || !root.getGlobalVisibleRect(new Rect()))
                    continue;
                Bundle args = (Bundle) fragment.getClass().getMethod("getArguments").invoke(fragment);
                if (matches(args)) return true;
            }
        } catch (Exception unavailable) {
            // A detached or unidentified page does not own a status popup.
        }
        return false;
    }

    private boolean matches(Bundle args) {
        if (args == null) return false;
        String data = args.getString("_data");
        if (data != null && matches(Uri.parse(data))) return true;
        Object board = args.get("bid");
        if (!boardList || board == null) return false;
        String address = board.toString();
        return matches(Uri.parse(address.startsWith(authority + "/") ? "http://" + address : address));
    }

    private boolean matches(Uri address) {
        if (address == null || !authority.equals(address.getAuthority())) return false;
        String current = address.getPath();
        return current != null && (boardList ? path.equals(current) || path.equals(current + "/")
                : current.startsWith(path) || path.equals(current + "/"));
    }

    private String message(String status) {
        if (!paced) return "爆サイのスレ一覧を取得中…";
        return "レート制限にならないようにゆっくり読み込みしています。\n" + status;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private void dismiss() {
        if (visible == this) visible = null;
        if (popup != null) popup.dismiss();
        popup = null;
        label = null;
    }

    @Override public void close() {
        if (closed) return;
        closed = true;
        MAIN.removeCallbacks(tick);
        MAIN.post(this::dismiss);
    }
}
