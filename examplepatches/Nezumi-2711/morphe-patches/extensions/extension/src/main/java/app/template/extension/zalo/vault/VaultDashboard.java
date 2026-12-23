package app.template.extension.zalo.vault;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.ui.ZaloForm;
import app.template.extension.zalo.ui.ZaloUi;

/** The page behind the Status row: is the backup healthy, what is in the vault, and the details. Updates while open. */
final class VaultDashboard {
    private static final long REFRESH_MS = 2_000;
    private static final int DEV_TAPS = 7;

    private final Context context;
    private final boolean dark;
    private final boolean vi;
    private final Runnable onDevMode;
    private final Dialog page;
    private final LinearLayout list;
    private String shown;
    private int taps;
    private long firstTap;

    private VaultDashboard(Context context, String title, boolean dark, boolean vi, Runnable onDevMode) {
        this.context = context;
        this.dark = dark;
        this.vi = vi;
        this.onDevMode = onDevMode;
        page = ZaloUi.page(context, title, dark);
        list = page.findViewById(android.R.id.content).findViewWithTag("nezumi-list");
        int side = ZaloUi.px(context, 16);
        list.setPadding(side, side, side, ZaloUi.px(context, 32));
    }

    /** {@code onDevMode} runs after 7 quick taps on the state card; {@code onClosed} when the page is left. */
    static void show(Context context, String title, boolean dark, boolean vi, Runnable onDevMode, Runnable onClosed) {
        VaultDashboard dashboard = new VaultDashboard(context, title, dark, vi, onDevMode);
        dashboard.page.setOnDismissListener(dialog -> onClosed.run());
        dashboard.page.show();
        dashboard.page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        dashboard.refresh();
    }

    private void refresh() {
        VaultServices.RESTORES.execute(() -> {
            VaultStatus status;
            try {
                status = VaultStatus.load(context);
            } catch (RuntimeException failure) {
                NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, "VaultDashboard", "status unavailable", failure);
                status = null;
            }
            VaultStatus loaded = status;
            VaultServices.MAIN.post(() -> {
                if (!page.isShowing()) return;
                render(loaded);
                VaultServices.MAIN.postDelayed(() -> {
                    if (page.isShowing()) refresh();
                }, REFRESH_MS);
            });
        });
    }

    private void render(VaultStatus status) {
        if (status == null) {
            if (shown == null) list.addView(ZVaultSettings.small(context, dark,
                vi ? "Không đọc được trạng thái" : "Status unavailable", 14));
            shown = "";
            return;
        }
        VaultStatus.State state = status.state(System.currentTimeMillis());
        String server = VaultConfig.hasCredentials(context)
            ? ZVaultSettings.hostOf(VaultConfig.endpoint(context)) + " · " + VaultConfig.bucket(context)
            : (vi ? "Chưa thiết lập" : "Not set up");
        String[][] files = {
            { vi ? "Dung lượng" : "Size", status.files == 0 ? "0 KB" : ZVaultSettings.formatSize(status.fileBytes) },
            { vi ? "Đang chờ" : "Waiting", VaultStatus.number(status.pending, vi) },
            status.lost == 0 ? null : new String[] { vi ? "Đã mất trước khi kịp sao lưu" : "Gone before the backup",
                VaultStatus.number(status.lost, vi) },
            { vi ? "Tải lên gần nhất" : "Last upload", VaultStatus.when(status.lastUpload, vi) },
            status.backfillAt == 0 ? null : new String[] { vi ? "Quét tệp bị sót" : "Missed files scan",
                "+" + VaultStatus.number(status.backfillAdded, vi) + " · " + VaultStatus.when(status.backfillAt, vi) },
        };
        String[][] messages = {
            { vi ? "Sao lưu tin nhắn" : "Message backup", status.messagesOn ? (vi ? "Đang bật" : "On") : (vi ? "Đang tắt" : "Off") },
            !status.messagesOn ? null : new String[] { vi ? "Lần chạy gần nhất" : "Last run", VaultStatus.when(status.messagesAt, vi) },
        };
        String[][] connection = {
            { vi ? "Máy chủ" : "Server", server },
            { vi ? "Mạng hiện tại" : "Network now", !status.online ? (vi ? "Không có mạng" : "Offline")
                : status.wifi ? "Wi‑Fi" : (vi ? "Dữ liệu di động" : "Mobile data") },
            { vi ? "Sao lưu qua" : "Backs up over", status.wifiOnly ? (vi ? "Chỉ Wi‑Fi" : "Wi‑Fi only")
                : (vi ? "Mọi mạng" : "Any network") },
        };
        String advice = status.advice(state, vi);
        String content = state + advice + status.files + '/' + status.messages
            + java.util.Arrays.deepToString(new Object[] { files, messages, connection });
        // Rebuilt only on a change, so that TalkBack keeps its place.
        if (content.equals(shown)) return;
        shown = content;
        list.removeAllViews();
        list.addView(stateCard(state, advice));
        LinearLayout totals = new LinearLayout(context);
        totals.addView(total("file", status.files, vi ? "Tệp máy này đã tải lên" : "Files this phone uploaded"), half(0));
        totals.addView(total("chat", status.messages, vi ? "Tin nhắn đã sao lưu" : "Messages backed up"), half(12));
        list.addView(totals, below(12));
        details(vi ? "Ảnh, video và tệp" : "Photos, videos and files", files);
        details(vi ? "Tin nhắn" : "Messages", messages);
        details(vi ? "Kết nối" : "Connection", connection);
    }

    private View stateCard(VaultStatus.State state, String advice) {
        String icon;
        int color;
        switch (state) {
            case INCOMPATIBLE:
            case ERROR:
                icon = "warning";
                color = ZaloForm.ERROR_COLOR;
                break;
            case NOT_SET_UP:
            case OVERDUE:
                icon = "warning";
                color = dark ? 0xFFF0A24A : 0xFFB25E00;
                break;
            case OK:
                icon = "check_circle";
                color = dark ? 0xFF4CC38A : 0xFF1B8A4B;
                break;
            case WORKING:
                icon = "cloud_upload";
                color = ZaloUi.accentColor(dark);
                break;
            default:
                icon = "clock_1";
                color = ZaloUi.accentColor(dark);
        }
        int surface = ZaloUi.surface(context, dark);
        LinearLayout card = card();
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(ZVaultSettings.rounded(ZVaultSettings.blend(color, surface, 0.12f), 14, context));
        LinearLayout.LayoutParams tile = new LinearLayout.LayoutParams(ZaloUi.px(context, 44), ZaloUi.px(context, 44));
        tile.rightMargin = ZaloUi.px(context, 14);
        card.addView(ZVaultSettings.iconTile(context, icon, dark, 44, 14, ZVaultSettings.blend(color, surface, 0.22f), color, 24), tile);
        LinearLayout texts = ZVaultSettings.titled(context, dark, VaultStatus.title(state, vi), advice, 17);
        ((TextView) texts.getChildAt(1)).setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        card.setOnClickListener(view -> countTap());
        return card;
    }

    private void countTap() {
        long now = System.currentTimeMillis();
        if (now - firstTap > 3000) {
            firstTap = now;
            taps = 0;
        }
        if (++taps < DEV_TAPS) return;
        taps = 0;
        onDevMode.run();
    }

    private View total(String icon, long value, String label) {
        LinearLayout card = card();
        card.setOrientation(LinearLayout.VERTICAL);
        int accent = ZaloUi.accentColor(dark);
        card.addView(ZVaultSettings.iconTile(context, icon, dark, 32, 10,
            ZVaultSettings.blend(accent, ZaloUi.surface(context, dark), 0.12f), accent, 18),
            new LinearLayout.LayoutParams(ZaloUi.px(context, 32), ZaloUi.px(context, 32)));
        TextView number = ZaloUi.text(context, VaultStatus.number(value, vi), dark);
        number.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        number.setTypeface(Typeface.create(number.getTypeface(), Typeface.BOLD));
        number.setPadding(0, ZaloUi.px(context, 10), 0, 0);
        card.addView(number);
        card.addView(ZVaultSettings.small(context, dark, label, 13));
        return card;
    }

    /** A heading and a card of label/value lines; null lines are left out. */
    private void details(String title, String[][] lines) {
        TextView heading = ZVaultSettings.section(context, dark, title);
        heading.setPadding(ZaloUi.px(context, 4), ZaloUi.px(context, 20), 0, ZaloUi.px(context, 8));
        list.addView(heading);
        LinearLayout card = card();
        card.setOrientation(LinearLayout.VERTICAL);
        int side = ZaloUi.px(context, 16);
        card.setPadding(side, ZaloUi.px(context, 6), side, ZaloUi.px(context, 6));
        for (String[] line : lines) {
            if (line == null) continue;
            LinearLayout row = new LinearLayout(context);
            row.setPadding(0, ZaloUi.px(context, 9), 0, ZaloUi.px(context, 9));
            TextView label = ZVaultSettings.small(context, dark, line[0], 14);
            label.setPadding(0, 0, ZaloUi.px(context, 16), 0);
            row.addView(label);
            TextView value = ZaloUi.text(context, line[1], dark);
            value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            value.setGravity(Gravity.END);
            row.addView(value, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            card.addView(row);
        }
        list.addView(card, below(0));
    }

    private LinearLayout card() {
        LinearLayout card = new LinearLayout(context);
        int padding = ZaloUi.px(context, 16);
        card.setPadding(padding, padding, padding, padding);
        card.setBackground(ZVaultSettings.rounded(ZaloUi.surface(context, dark), 14, context));
        return card;
    }

    private LinearLayout.LayoutParams half(int leftDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
        params.leftMargin = ZaloUi.px(context, leftDp);
        return params;
    }

    private LinearLayout.LayoutParams below(int topDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = ZaloUi.px(context, topDp);
        return params;
    }
}
