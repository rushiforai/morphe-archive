package app.template.extension.zalo.vault;

import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.template.extension.zalo.ui.ZaloForm;
import app.template.extension.zalo.ui.ZaloUi;

/** The top card of {@link VaultDashboard}: the state, server and network, and what has been backed up. */
final class VaultOverview {
    private static final int DEV_TAPS = 7;

    private final Context context;
    private final boolean dark;
    private final boolean vi;
    private final Runnable onDevMode;
    private int taps;
    private long firstTap;

    VaultOverview(Context context, boolean dark, boolean vi, Runnable onDevMode) {
        this.context = context;
        this.dark = dark;
        this.vi = vi;
        this.onDevMode = onDevMode;
    }

    /** The state, server and network, a tile for each count with its last time, and below them {@code action}. */
    View card(VaultStatus status, VaultStatus.State state, View action) {
        LinearLayout card = VaultViews.card(context, dark);
        card.setOrientation(LinearLayout.VERTICAL);
        card.addView(stateRow(state, status.advice(state, vi)));
        LinearLayout top = new LinearLayout(context);
        top.setGravity(Gravity.CENTER_VERTICAL);
        int accent = ZaloUi.accentColor(dark);
        int surface = ZaloUi.surface(context, dark);
        top.addView(VaultViews.iconText(context, dark, "server", status.server != null ? status.server
            : vi ? "Chưa thiết lập" : "Not set up", 13), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        // The icon is the network now, the words are what backups wait for, red is waiting.
        int color = !status.online || status.wifiOnly && !status.wifi ? ZaloForm.ERROR_COLOR : VaultViews.good(dark);
        TextView network = VaultViews.iconText(context, dark, !status.online ? "wifi_off" : status.wifi ? "wifi" : "mobile_data", color,
            !status.online ? (vi ? "Không có mạng" : "Offline") : status.wifiOnly ? (vi ? "Chỉ Wi‑Fi" : "Wi‑Fi only")
                : (vi ? "Mọi mạng" : "Any network"), 12);
        network.setTextColor(color);
        network.setPadding(ZaloUi.px(context, 10), ZaloUi.px(context, 6), ZaloUi.px(context, 10), ZaloUi.px(context, 6));
        network.setBackground(ZVaultSettings.rounded(ZVaultSettings.blend(color, surface, 0.12f), 14, context));
        LinearLayout.LayoutParams pill = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pill.leftMargin = ZaloUi.px(context, 8);
        top.addView(network, pill);
        card.addView(top, VaultViews.below(context, 12));

        List<View> tiles = new ArrayList<>();
        tiles.add(tile("cloud_upload", accent, VaultStatus.number(status.files, vi), vi ? "Tệp" : "Files", status.lastUpload));
        tiles.add(tile("chat", VaultCharts.kindColors(dark)[VaultEntry.Kind.MESSAGES.ordinal()],
            status.messagesOn ? VaultStatus.number(status.messages, vi) : vi ? "Tắt" : "Off", vi ? "Tin nhắn" : "Messages",
            status.messagesOn ? status.messagesAt : 0));
        // Always shown, so that the grid stays two by two. Older rows are pruned after 30 days (VaultWorker).
        boolean lost = status.lost > 0;
        tiles.add(tile(lost ? "warning" : "check_circle", lost ? ZaloForm.ERROR_COLOR : VaultViews.good(dark),
            VaultStatus.number(status.lost, vi), vi ? "Mất trước khi sao lưu · 30 ngày" : "Gone before backup · 30 days", 0));
        tiles.add(tile("retry", VaultViews.good(dark), status.backfillAt == 0 ? "—" : "+" + VaultStatus.number(status.backfillAdded, vi),
            vi ? "Quét sót" : "Missed scan", status.backfillAt));
        LinearLayout row = null;
        for (int index = 0; index < tiles.size(); index++) {
            if (index % 2 == 0) {
                row = new LinearLayout(context);
                card.addView(row, VaultViews.below(context, index == 0 ? 10 : 8));
            }
            LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
            if (index % 2 == 1) half.leftMargin = ZaloUi.px(context, 8);
            row.addView(tiles.get(index), half);
        }
        if (action != null) card.addView(action, VaultViews.below(context, 12));
        return card;
    }

    /** A tinted box: icon and count, and below them what it counts and when that last grew. */
    private View tile(String icon, int color, String value, String label, long at) {
        LinearLayout tile = new LinearLayout(context);
        tile.setOrientation(LinearLayout.VERTICAL);
        int padding = ZaloUi.px(context, 12);
        tile.setPadding(padding, padding, padding, padding);
        tile.setBackground(ZVaultSettings.rounded(ZVaultSettings.blend(color, ZaloUi.surface(context, dark), 0.10f), 12, context));
        TextView count = VaultViews.bold(VaultViews.iconText(context, dark, icon, color, value, 20));
        count.setTextColor(ZaloUi.primaryText(context, dark));
        count.setCompoundDrawablePadding(ZaloUi.px(context, 8));
        tile.addView(count);
        TextView note = ZVaultSettings.small(context, dark, label + (at == 0 ? "" : " · " + VaultLabels.ago(at)), 12);
        note.setPadding(0, ZaloUi.px(context, 4), 0, 0);
        tile.addView(note);
        return tile;
    }

    private View stateRow(VaultStatus.State state, String advice) {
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
                color = VaultViews.good(dark);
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
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams tile = new LinearLayout.LayoutParams(ZaloUi.px(context, 44), ZaloUi.px(context, 44));
        tile.rightMargin = ZaloUi.px(context, 14);
        row.addView(ZVaultSettings.iconTile(context, icon, dark, 44, 14, ZVaultSettings.blend(color, surface, 0.16f), color, 24), tile);
        LinearLayout texts = ZVaultSettings.titled(context, dark, VaultStatus.title(state, vi), advice, 17);
        ((TextView) texts.getChildAt(0)).setTextColor(color);
        ((TextView) texts.getChildAt(1)).setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        if (advice.isEmpty()) texts.getChildAt(1).setVisibility(View.GONE);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        row.setOnClickListener(view -> countTap());
        return row;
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
}
