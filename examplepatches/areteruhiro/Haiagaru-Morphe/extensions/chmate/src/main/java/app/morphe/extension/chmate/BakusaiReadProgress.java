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
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.List;

/** Noninteractive status for a Bakusai thread or thread-list request. */
final class BakusaiReadProgress implements AutoCloseable {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final int INITIAL_DELAY_MS = 500;
    private static final int DESTINATION_RETRY_MS = 250;
    private static final int DESTINATION_TIMEOUT_MS = 2500;
    private static BakusaiReadProgress visible;
    private static String lastListAdvicePath;
    private static long lastListAdviceAt;

    private final Runnable tick = this::render;
    private final String authority;
    private final String path;
    private final boolean boardList;
    private final Uri original;
    private final long destinationDeadline;
    private final long timeoutDeadline;

    BakusaiReadProgress(String authority, String board, String thread, String originalUrl, int timeoutMs) {
        long now = SystemClock.elapsedRealtime();
        destinationDeadline = now + DESTINATION_TIMEOUT_MS;
        timeoutDeadline = timeoutMs > 0 ? now + timeoutMs : 0;
        this.authority = authority;
        boardList = thread == null;
        path = boardList ? "/" + board + "/" : "/test/read.cgi/" + board + "/" + thread + "/";
        original = Uri.parse(originalUrl);
    }

    long remainingTimeoutMillis() {
        if (timeoutDeadline == 0) return 0;
        return Math.max(0, timeoutDeadline - SystemClock.elapsedRealtime());
    }

    private volatile long waitUntil;
    private volatile int pendingPages;
    private volatile int cachedPages;
    private volatile boolean closed;
    private volatile boolean uiDismissed;
    private BakusaiThreadFetchService.Session notification;
    private WeakReference<Activity> owner;
    private PopupWindow popup;
    private TextView label;
    private volatile List<SiteBoardProtocol.Entry> received = Collections.emptyList();
    private PopupWindow preview;
    private TextView previewTitle;
    private PreviewRows previewRows;

    void publish(List<SiteBoardProtocol.Entry> entries) {
        if (closed || boardList) return;
        received = entries;
        MAIN.removeCallbacks(tick);
        MAIN.post(tick);
    }

    void start() {
        // Avoid flashing the banner when the first list page is available immediately.
        if (!boardList) {
            Context app = Haiagaru.applicationContextForExtension();
            if (app != null) {
                boolean notify = app.getSharedPreferences(SiteBoardGateway.PREFS, Context.MODE_PRIVATE)
                        .getBoolean(SiteBoardGateway.NOTIFY_BAKUSAI_THREAD_FETCH, true);
                boolean background = app.getSharedPreferences(SiteBoardGateway.PREFS, Context.MODE_PRIVATE)
                        .getBoolean(SiteBoardGateway.BACKGROUND_BAKUSAI_THREAD_FETCH, false);
                notification = BakusaiThreadFetchService.begin(app, original.toString(), notify, background);
            }
        }
        MAIN.postDelayed(tick, INITIAL_DELAY_MS);
    }

    void remaining(int pages) {
        pendingPages = pages;
        notifyStatus();
    }

    void cachedPage() {
        cachedPages++;
        notifyStatus();
    }

    void completed(int responses) {
        if (notification != null) notification.finish(true, "・" + responses + "件");
        notification = null;
    }

    void failed() {
        if (notification != null) notification.finish(false, "");
        notification = null;
    }

    private void notifyStatus() {
        BakusaiThreadFetchService.Session session = notification;
        if (session != null) session.update(message().replace('\n', '・'));
    }

    void waiting(long delay) {
        if (delay <= 0 || closed) return;
        waitUntil = SystemClock.elapsedRealtime() + delay;
        notifyStatus();
        refresh();
    }

    void requesting() {
        if (waitUntil == 0 || closed) return;
        waitUntil = 0;
        notifyStatus();
        refresh();
    }

    private void refresh() {
        MAIN.removeCallbacks(tick);
        MAIN.post(tick);
    }

    private void render() {
        if (closed || uiDismissed) return;
        Activity activity = Haiagaru.toolbarActivity(null);
        boolean ownsRequest = activity != null && !activity.isFinishing() && !activity.isDestroyed()
                && (owner == null || owner.get() == activity) && showsRequest(activity);
        if (!ownsRequest || popup == null && !activity.hasWindowFocus()) {
            // ChMate can send the request before its destination pane is resumed or measured.
            if (owner == null && SystemClock.elapsedRealtime() < destinationDeadline)
                MAIN.postDelayed(tick, DESTINATION_RETRY_MS);
            else dismissDisplay();
            return;
        }
        String status = message();
        if (popup == null) {
            if (visible != null && visible != this) visible.dismissDisplay();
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
                label.setText(status);
                popup.showAtLocation(anchor, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, dp(activity, 64));
                visible = this;
            } catch (RuntimeException unavailable) {
                dismiss();
                return;
            }
        } else {
            label.setText(status);
        }
        renderPreview(activity);
        MAIN.postDelayed(tick, 1000);
    }

    private void renderPreview(Activity activity) {
        List<SiteBoardProtocol.Entry> rows = received;
        if (rows.isEmpty() || !activity.getSharedPreferences(SiteBoardGateway.PREFS, Context.MODE_PRIVATE)
                .getBoolean(SiteBoardGateway.BAKUSAI_PARTIAL_PREVIEW, false)) {
            if (preview != null) dismissPreview();
            return;
        }
        if (preview == null) {
            View anchor = activity.getWindow().getDecorView();
            LinearLayout panel = new LinearLayout(activity);
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setBackgroundColor(0xff282828);
            previewTitle = new TextView(activity);
            previewTitle.setTextColor(0xffeeeeee);
            previewTitle.setPadding(dp(activity, 12), dp(activity, 8), dp(activity, 12), dp(activity, 8));
            panel.addView(previewTitle);
            ListView list = new ListView(activity);
            list.setDividerHeight(dp(activity, 1));
            previewRows = new PreviewRows(list);
            list.setAdapter(previewRows);
            panel.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
            int height = Math.min(dp(activity, 280), anchor.getHeight() / 3);
            if (height < dp(activity, 96)) {
                dismissPreview();
                return;
            }
            preview = new PopupWindow(panel, Math.min(dp(activity, 500), anchor.getWidth()), height, false);
            preview.setElevation(dp(activity, 4));
            try {
                preview.showAtLocation(anchor, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0,
                        dp(activity, 72) + Math.max(dp(activity, 54), label.getHeight()));
            } catch (RuntimeException unavailable) {
                dismissPreview();
                return;
            }
        }
        if (previewRows.rows != rows) {
            previewTitle.setText("取得済み " + rows.size() + "件（NG判定前）");
            previewRows.update(rows);
        }
    }

    private static final class PreviewRows extends BaseAdapter {
        final ListView list;
        List<SiteBoardProtocol.Entry> rows = Collections.emptyList();

        PreviewRows(ListView list) { this.list = list; }

        void update(List<SiteBoardProtocol.Entry> next) {
            int first = list.getFirstVisiblePosition();
            View top = list.getChildAt(0);
            String firstNumber = first < rows.size() && top != null ? rows.get(first).original : null;
            int offset = top == null ? 0 : top.getTop();
            rows = next;
            notifyDataSetChanged();
            if (firstNumber == null) return;
            for (int i = 0; i < rows.size(); i++) {
                if (firstNumber.equals(rows.get(i).original)) {
                    list.setSelectionFromTop(i, offset);
                    break;
                }
            }
        }

        @Override public int getCount() { return rows.size(); }
        @Override public Object getItem(int position) { return rows.get(position); }
        @Override public long getItemId(int position) { return Long.parseLong(rows.get(position).original); }
        @Override public boolean hasStableIds() { return true; }

        @Override public View getView(int position, View recycled, ViewGroup parent) {
            TextView text = recycled instanceof TextView ? (TextView) recycled : new TextView(list.getContext());
            text.setTextColor(0xffeeeeee);
            text.setTextSize(14);
            text.setPadding(dp(list.getContext(), 12), dp(list.getContext(), 8),
                    dp(list.getContext(), 12), dp(list.getContext(), 8));
            SiteBoardProtocol.Entry row = rows.get(position);
            String body = android.text.Html.fromHtml(row.body, android.text.Html.FROM_HTML_MODE_LEGACY).toString();
            text.setText("No." + row.original + "  " + row.name + "\n" + body.trim());
            return text;
        }
    }

    private void dismissPreview() {
        if (preview != null) preview.dismiss();
        preview = null;
        previewTitle = null;
        previewRows = null;
    }

    void listFailed() {
        if (boardList) MAIN.post(() -> showListAdvice(
                SystemClock.elapsedRealtime() + DESTINATION_TIMEOUT_MS));
    }

    private void showListAdvice(long deadline) {
        Activity activity = Haiagaru.toolbarActivity(null);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || !activity.hasWindowFocus() || !showsRequest(activity)) {
            if (SystemClock.elapsedRealtime() < deadline)
                MAIN.postDelayed(() -> showListAdvice(deadline), DESTINATION_RETRY_MS);
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (path.equals(lastListAdvicePath) && now - lastListAdviceAt < 5000) return;
        lastListAdvicePath = path;
        lastListAdviceAt = now;
        Toast.makeText(activity, "爆サイ：一覧取得間隔をオンに\n"
                + "Cookieブロックもオンにしてください。",
                Toast.LENGTH_LONG).show();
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
            String version = RuntimeVersion.get(activity);
            if (version == null) return false;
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
        String address = Uri.decode(board.toString());
        return matches(Uri.parse(address.startsWith(authority + "/") ? "http://" + address : address));
    }

    private boolean matches(Uri address) {
        if (address == null) return false;
        if (authority.equals(address.getAuthority())) return matchesPath(path, address.getPath());
        return original.getHost() != null && original.getHost().equalsIgnoreCase(address.getHost())
                && matchesPath(original.getPath(), address.getPath());
    }

    private boolean matchesPath(String expected, String actual) {
        if (expected == null || actual == null) return false;
        String base = expected.endsWith("/") ? expected : expected + "/";
        return base.equals(actual) || base.equals(actual + "/") || !boardList && actual.startsWith(base);
    }

    private String message() {
        long now = SystemClock.elapsedRealtime();
        long waitMs = Math.max(0, waitUntil - now);
        String title = boardList ? "爆サイのスレ一覧" : "爆サイのスレ本文";
        String status = waitMs > 0 ? "次の通信まで " + seconds(waitMs) + " 秒" : "取得中…";
        int pages = pendingPages;
        if (pages > 0) {
            long estimate = waitMs + (pages - 1L) * SiteBoardGateway.BAKUSAI_READ_INTERVAL_MS;
            status += "\n取得予定の残り " + pages + " ページ";
            if (estimate > 0) status += "（待機の目安 約 " + seconds(estimate) + " 秒、通信時間を除く）";
        }
        if (timeoutDeadline > now) {
            status += "\n設定したタイムアウトまで 約 " + seconds(timeoutDeadline - now) + " 秒";
        }
        if (cachedPages > 0) status += "\n取得済みページを再利用 " + cachedPages + "件";
        return title + "\n" + status;
    }

    private static long seconds(long millis) {
        return (millis + 999) / 1000;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private void dismiss() {
        if (visible == this) visible = null;
        dismissPreview();
        received = Collections.emptyList();
        if (popup != null) popup.dismiss();
        popup = null;
        label = null;
    }

    private void dismissDisplay() {
        if (uiDismissed) return;
        uiDismissed = true;
        MAIN.removeCallbacks(tick);
        MAIN.post(this::dismiss);
    }

    @Override public void close() {
        if (closed) return;
        if (notification != null) failed();
        closed = true;
        MAIN.removeCallbacks(tick);
        MAIN.post(this::dismiss);
    }
}
