package app.template.extension.zalo.vault;

import android.app.Dialog;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntConsumer;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.ui.ZaloForm;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * The page behind the "Backup vault" row: is the backup healthy, what the server holds, what is waiting and why. Mostly
 * charts; a tap on one opens its files ({@link VaultFiles}). The status updates while open; the bucket is listed once.
 */
final class VaultDashboard {
    private static final long REFRESH_MS = 2_000;
    /** Rows in each "largest" chart. */
    private static final int TOP = 5;

    private final Context context;
    private final boolean dark;
    private final boolean vi;
    private final VaultOverview overview;
    final Dialog page;
    final LinearLayout list;
    private final Runnable refresh = this::refresh;
    private String shown;
    /** Files were waiting in the last round. */
    private boolean waiting;
    /** A manual run was going on in the last round. */
    private boolean backingUp;
    /** Counts refreshes; only the newest one is shown. */
    private int round;
    private int month = VaultTotals.MONTHS - 1;

    VaultDashboard(Context context, String title, boolean dark, boolean vi, Runnable onDevMode) {
        this.context = context;
        this.dark = dark;
        this.vi = vi;
        overview = new VaultOverview(context, dark, vi, onDevMode);
        page = ZaloUi.page(context, title, dark);
        list = page.findViewById(android.R.id.content).findViewWithTag("nezumi-list");
        int side = ZaloUi.px(context, 16);
        list.setPadding(side, side, side, ZaloUi.px(context, 32));
    }

    /** {@code onDevMode} runs after 7 quick taps on the state card; {@code onClosed} when the page is left. */
    static void show(Context context, String title, boolean dark, boolean vi, Runnable onDevMode, Runnable onClosed) {
        VaultDashboard dashboard = new VaultDashboard(context, title, dark, vi, onDevMode);
        dashboard.page.setOnDismissListener(dialog -> onClosed.run());
        VaultViews.showPage(dashboard.page);
        dashboard.refresh();
        dashboard.reload(false);
    }

    /** Lists the bucket again in the background; the page shows the last listing meanwhile. */
    private void reload(boolean full) {
        if (!VaultServices.active() || VaultCatalog.refreshing()) return;
        VaultCatalog.refresh(context.getApplicationContext(), full, this::refreshNow);
        refreshNow();
    }

    /** Right after a tap, without waiting for the next round. */
    private void refreshNow() {
        VaultServices.MAIN.removeCallbacks(refresh);
        refresh();
    }

    private void refresh() {
        if (!page.isShowing()) return;
        int current = ++round;
        VaultServices.RESTORES.execute(() -> {
            VaultStatus status;
            List<VaultEntry> objects = Collections.emptyList();
            try {
                status = VaultStatus.load(context);
                objects = VaultCatalog.entries(context);
            } catch (RuntimeException failure) {
                NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, "VaultDashboard", "status unavailable", failure);
                status = null;
            }
            VaultStatus loaded = status;
            List<VaultEntry> listed = objects;
            VaultServices.MAIN.post(() -> {
                // A tap started a newer round.
                if (!page.isShowing() || current != round) return;
                boolean running = VaultManualRun.running();
                VaultManualRun.Outcome outcome = VaultManualRun.outcome();
                if (backingUp && !running && outcome != null) {
                    Toast.makeText(context, VaultManualRun.resultText(outcome, vi), Toast.LENGTH_LONG).show();
                }
                boolean ended = backingUp && !running;
                backingUp = running;
                render(loaded, listed);
                VaultServices.MAIN.postDelayed(refresh, REFRESH_MS);
                boolean wasWaiting = waiting;
                waiting = loaded != null && loaded.pending > 0;
                // A run ended or the last one just went up: count it below too.
                if (ended || wasWaiting && loaded != null && !waiting) reload(false);
            });
        });
    }

    void render(VaultStatus status, List<VaultEntry> objects) {
        if (status == null) {
            if (shown == null) list.addView(ZVaultSettings.small(context, dark,
                vi ? "Không đọc được trạng thái" : "Status unavailable", 14));
            shown = "";
            return;
        }
        long now = System.currentTimeMillis();
        VaultStatus.State state = status.state(now);
        String advice = status.advice(state, vi);
        boolean running = VaultManualRun.running();
        int left = VaultManualRun.left();
        boolean textOn = TextBackup.enabled(context);
        String content = state + advice + status.setUp + textOn + running + left + status.files + '/' + Arrays.toString(status.waiting) + status.lost + '/' + month
            + '/' + status.listedAt + '/' + objects.size() + status.listing + status.listError
            + status.online + status.wifi + status.wifiOnly + status.server + status.messagesOn + status.messages + '/'
            + status.backfillAdded + '/' + VaultLabels.ago(status.lastUpload) + VaultLabels.ago(status.messagesAt) + VaultLabels.ago(status.backfillAt);
        // Rebuilt only on a change, so that TalkBack keeps its place.
        if (content.equals(shown)) return;
        shown = content;
        list.removeAllViews();
        list.addView(overview.card(status, state, status.setUp ? backupButton(running, left, textOn) : null));
        VaultTotals totals = status.listedAt == 0 ? null : VaultTotals.of(objects, now);
        if (status.setUp || totals != null) storage(status, totals);
        if (status.pending > 0) waiting(status);
        if (totals != null && totals.files > 0) {
            months(totals, now);
            chats(totals);
            largest(totals);
        }
    }

    // ==================== charts ====================

    /** What the bucket holds; before the first listing, or when the server refuses it, why there is nothing to show. */
    private void storage(VaultStatus status, VaultTotals totals) {
        boolean busy = status.listing;
        LinearLayout card = section(vi ? "Dung lượng trên S3" : "Storage on S3", busy ? "…" : vi ? "Làm mới" : "Refresh",
            busy ? null : () -> reload(true));
        if (totals != null) {
            TextView size = VaultViews.bold(VaultViews.text(context, dark,
                totals.bytes == 0 ? "0 KB" : ZVaultSettings.formatSize(totals.bytes), 32));
            card.addView(size);
            card.addView(ZVaultSettings.small(context, dark, VaultLabels.count(totals.files, vi) + (vi ? " · cập nhật " : " · updated ")
                + VaultStatus.when(status.listedAt, vi), 13));
        }
        String error = status.listError;
        if (!busy && error != null) {
            TextView failed = VaultViews.text(context, dark, (vi ? "Không đọc được danh sách trên máy chủ: " : "Could not list the server: ")
                + error + (!error.startsWith("access denied") ? "" : vi ? ". Khoá S3 cần quyền liệt kê (List) trên bucket."
                    : ". The S3 key needs permission to list the bucket."), 13);
            failed.setTextColor(ZaloForm.ERROR_COLOR);
            failed.setPadding(0, ZaloUi.px(context, 6), 0, 0);
            card.addView(failed);
        } else if (totals == null) {
            card.addView(ZVaultSettings.small(context, dark, vi ? "Đang đọc danh sách tệp trên máy chủ…" : "Listing the files on the server…", 13));
        }
        if (totals == null || totals.bytes == 0) return;
        String[] names = VaultLabels.kindNames(vi);
        String[] sizes = new String[names.length];
        String[] labels = new String[names.length];
        for (int index = 0; index < names.length; index++) {
            if (totals.kinds[index] == 0) continue;
            sizes[index] = ZVaultSettings.formatSize(totals.kinds[index]);
            labels[index] = names[index] + ": " + sizes[index];
        }
        IntConsumer openKind = kind -> {
            // Message packs are not files to look at or delete.
            if (kind != VaultEntry.Kind.MESSAGES.ordinal()) files(VaultEntry.Kind.values()[kind], null);
        };
        LinearLayout.LayoutParams bar = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(context, 48));
        bar.topMargin = ZaloUi.px(context, 14);
        bar.bottomMargin = ZaloUi.px(context, 8);
        card.addView(VaultCharts.split(context, totals.kinds, VaultCharts.kindColors(dark), labels, openKind), bar);
        card.addView(VaultCharts.legend(context, dark, names, sizes, VaultCharts.kindColors(dark), openKind));
    }

    private void waiting(VaultStatus status) {
        LinearLayout card = section((vi ? "Đang chờ sao lưu: " : "Waiting for backup: ") + VaultLabels.count(status.pending, vi), null, null);
        String[] names = vi ? new String[] { "Chờ Zalo tải", status.online ? "Chờ Wi‑Fi" : "Chờ mạng", "Lỗi, thử lại", "Sắp tải lên" }
            : new String[] { "Zalo download", status.online ? "Wi‑Fi" : "Connection", "Failed, retrying", "Next to upload" };
        String[] counts = new String[names.length];
        String[] labels = new String[names.length];
        for (int index = 0; index < names.length; index++) {
            if (status.waiting[index] == 0) continue;
            counts[index] = VaultStatus.number(status.waiting[index], vi);
            labels[index] = names[index] + ": " + counts[index];
        }
        LinearLayout.LayoutParams bar = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ZaloUi.px(context, 24));
        bar.bottomMargin = ZaloUi.px(context, 6);
        card.addView(VaultCharts.split(context, status.waiting, VaultCharts.waitingColors(dark), labels, null), bar);
        card.addView(VaultCharts.legend(context, dark, names, counts, VaultCharts.waitingColors(dark), null));
    }

    /** "Back up now", with the progress of the run in its place while one goes on. */
    private View backupButton(boolean running, int left, boolean textOn) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        TextView now = ZaloUi.button(context, !running ? (vi ? "Sao lưu ngay" : "Back up now")
            : left == 0 ? (vi ? "Đang sao lưu…" : "Backing up…")
            : vi ? "Đang sao lưu… còn " + VaultStatus.number(left, true) + " tệp"
            : "Backing up… " + VaultStatus.number(left, false) + (left == 1 ? " file left" : " files left"), true, dark);
        now.setGravity(Gravity.CENTER);
        now.setEnabled(!running);
        now.setAlpha(running ? 0.5f : 1);
        now.setOnClickListener(view -> backUpNow());
        box.addView(now, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (!textOn) {
            TextView note = ZVaultSettings.small(context, dark, vi ? "Tin nhắn: đang tắt" : "Messages: off", 12);
            note.setGravity(Gravity.CENTER);
            note.setPadding(0, ZaloUi.px(context, 4), 0, 0);
            box.addView(note);
        }
        return box;
    }

    private void backUpNow() {
        if (!VaultServices.online(context)) {
            Toast.makeText(context, vi ? "Không có mạng" : "No connection", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!VaultConfig.wifiOnly(context) || VaultServices.onWifi(context)) {
            runNow(false);
            return;
        }
        boolean textOn = TextBackup.enabled(context);
        ZaloUi.confirm(context, dark, vi ? "Dùng dữ liệu di động?" : "Use mobile data?",
            vi ? "Bạn đang bật “Chỉ sao lưu qua Wi‑Fi”. Cho phép tải lên " + (textOn ? "tin nhắn, " : "")
                + "tệp đang chờ và tệp bị sót tìm được khi quét qua dữ liệu di động, chỉ lần này?"
                : "“Wi‑Fi only” is on. Upload " + (textOn ? "messages, " : "")
                + "waiting files and missed files found by the scan over mobile data, just this once?",
            vi ? "Chờ Wi‑Fi" : "Wait for Wi‑Fi", vi ? "Dùng lần này" : "Use it once", () -> { }, () -> runNow(true));
    }

    private void runNow(boolean mobileData) {
        VaultWorker.runNow(mobileData);
        backingUp = true;
        refreshNow();
    }

    private void months(VaultTotals totals, long now) {
        LinearLayout card = section(vi ? "Tải lên theo tháng" : "Uploaded per month", null, null);
        String[] names = new String[VaultTotals.MONTHS];
        for (int index = 0; index < names.length; index++) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(now);
            // The first of the month: every month has one.
            calendar.set(Calendar.DAY_OF_MONTH, 1);
            calendar.add(Calendar.MONTH, index - names.length + 1);
            names[index] = vi ? "T" + (calendar.get(Calendar.MONTH) + 1)
                : new SimpleDateFormat("MMM", Locale.US).format(calendar.getTime());
        }
        card.addView(VaultCharts.columns(context, dark, totals.months, names, VaultCharts.kindColors(dark), month, tapped -> {
            month = tapped;
            refreshNow();
        }));
    }

    private void chats(VaultTotals totals) {
        if (totals.chats.isEmpty()) return;
        LinearLayout card = section(vi ? "Hội thoại chiếm nhiều nhất" : "Largest conversations", null, null);
        List<Map.Entry<String, long[]>> chats = new ArrayList<>(totals.chats.entrySet());
        Collections.sort(chats, (a, b) -> Long.compare(VaultTotals.sum(b.getValue()), VaultTotals.sum(a.getValue())));
        long max = VaultTotals.sum(chats.get(0).getValue());
        for (Map.Entry<String, long[]> chat : chats.subList(0, Math.min(TOP, chats.size()))) {
            String name = null;
            for (VaultEntry entry : totals.largest) {
                if (chat.getKey().equals(entry.owner)) {
                    name = VaultLabels.chatName(entry, vi);
                    break;
                }
            }
            card.addView(VaultCharts.row(context, dark, name, chat.getValue(), max, VaultCharts.kindColors(dark),
                () -> files(null, chat.getKey())));
        }
    }

    private void largest(VaultTotals totals) {
        LinearLayout card = section(vi ? "Tệp lớn nhất" : "Largest files", vi ? "Xem tất cả" : "See all", () -> files(null, null));
        long max = totals.largest.get(0).size;
        for (VaultEntry entry : totals.largest.subList(0, Math.min(TOP, totals.largest.size()))) {
            long[] values = new long[VaultEntry.Kind.values().length];
            values[entry.kind().ordinal()] = entry.size;
            card.addView(VaultCharts.row(context, dark, entry.fileName(null), values, max, VaultCharts.kindColors(dark),
                () -> VaultPreview.show(context, entry, Collections.singletonList(entry), dark, vi, this::refreshNow)));
        }
    }

    private void files(VaultEntry.Kind kind, String owner) {
        VaultFiles.show(context, dark, vi, kind, owner, this::refreshNow);
    }

    // ==================== pieces ====================

    /** Adds a card with a title and, on the right, an optional action. */
    private LinearLayout section(String title, String action, Runnable onAction) {
        LinearLayout card = VaultViews.card(context, dark);
        card.setOrientation(LinearLayout.VERTICAL);
        LinearLayout head = new LinearLayout(context);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(0, 0, 0, ZaloUi.px(context, 8));
        head.addView(VaultViews.bold(VaultViews.text(context, dark, title, 14)),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (action != null) {
            TextView button = VaultViews.text(context, dark, action, 14);
            button.setTextColor(ZaloUi.accentColor(dark));
            button.setGravity(Gravity.CENTER_VERTICAL);
            button.setMinHeight(ZaloUi.px(context, 40));
            button.setPadding(ZaloUi.px(context, 12), 0, 0, 0);
            head.addView(button);
            if (onAction != null) head.setOnClickListener(view -> onAction.run());
        }
        card.addView(head);
        list.addView(card, VaultViews.below(context, 12));
        return card;
    }
}
