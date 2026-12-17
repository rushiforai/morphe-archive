package dev.betteronenote.extension;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

/**
 * Compact Liquid Glass popover showing real OneNote sync state with Fluent UI icons,
 * last synced time, exact failure/conflict/pending explanation, and Copy Error / Details / Sync Now actions.
 */
public final class SyncStatusPopup {
    private SyncStatusPopup() {}

    public static PopupWindow show(Activity activity, View anchor) {
        boolean dark = TablePopups.isDark(activity);
        int fg = dark ? 0xFFF3F3F8 : 0xFF1A1A20;
        int muted = dark ? 0xFFA2A2B2 : 0xFF606070;
        int chipBg = dark ? 0x26FFFFFF : 0x12000000;
        int chipBorder = dark ? 0x33FFFFFF : 0x22000000;
        int accent = dark ? 0xFF9B51E0 : 0xFF7719AA;

        int cardW = TablePopups.dp(activity, 312);
        int padH = TablePopups.dp(activity, 14);
        int padV = TablePopups.dp(activity, 12);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(padH, padV, padH, padV);
        root.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.POPUP, 16f));
        root.setClipToOutline(true);
        root.setElevation(TablePopups.dp(activity, 14));

        // Header: Fluent icon + headline
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        ImageView iconView = new ImageView(activity);
        int iconPx = TablePopups.dp(activity, 20);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(iconPx, iconPx);
        iconLp.setMarginEnd(TablePopups.dp(activity, 8));
        header.addView(iconView, iconLp);

        TextView headlineView = new TextView(activity);
        headlineView.setTextColor(fg);
        headlineView.setTextSize(15f);
        headlineView.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        header.addView(headlineView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(header, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(activity, 4)));

        // Location + last synced metadata
        TextView metaView = new TextView(activity);
        metaView.setTextColor(muted);
        metaView.setTextSize(11.5f);
        root.addView(metaView, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(activity, 8)));

        // Explanation / error reason
        TextView detailView = new TextView(activity);
        detailView.setTextColor(fg);
        detailView.setTextSize(13f);
        detailView.setLineSpacing(0f, 1.18f);
        root.addView(detailView, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(activity, 12)));

        // Action buttons
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);

        Button detailsBtn = TablePopups.chipButton(activity, "Details", fg, chipBg, chipBorder);
        LinearLayout.LayoutParams detailsLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, TablePopups.dp(activity, 34));
        detailsLp.setMarginEnd(TablePopups.dp(activity, 6));
        actions.addView(detailsBtn, detailsLp);

        Button copyErrBtn = TablePopups.chipButton(activity, "Copy Error", fg, chipBg, chipBorder);
        LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, TablePopups.dp(activity, 34));
        copyLp.setMarginEnd(TablePopups.dp(activity, 6));
        actions.addView(copyErrBtn, copyLp);

        Button syncBtn = TablePopups.chipButton(activity, "Sync Now", Color.WHITE, accent, accent);
        syncBtn.setTypeface(Typeface.DEFAULT_BOLD);
        actions.addView(syncBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, TablePopups.dp(activity, 34)));

        root.addView(actions, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final PopupWindow popup = new PopupWindow(root, cardW, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(TablePopups.dp(activity, 14));

        final String[] notebookIdHolder = {null};
        final String[] copyPayloadHolder = {null};
        final Runnable render = () -> {
            BetterPageBridge.SyncSnapshot snap = BetterPageBridge.getSyncSnapshot(activity);
            notebookIdHolder[0] = snap.notebookObjectId;

            iconView.setImageDrawable(FluentIcons.createSyncIcon(activity, snap.state, 20, dark));
            headlineView.setText(snap.headline);

            StringBuilder meta = new StringBuilder();
            if (snap.location != null && !snap.location.isEmpty()) {
                meta.append(snap.location);
            }
            if (snap.lastSynced != null && !snap.lastSynced.isEmpty()) {
                if (meta.length() > 0) meta.append("\n");
                meta.append("Last synced: ").append(snap.lastSynced);
            }
            if (meta.length() > 0) {
                metaView.setText(meta.toString());
                metaView.setVisibility(View.VISIBLE);
            } else {
                metaView.setVisibility(View.GONE);
            }

            detailView.setText(snap.detail);

            boolean hasError = snap.state == BetterPageBridge.SYNC_ERROR
                || snap.state == BetterPageBridge.SYNC_CONFLICT
                || snap.hasNativeErrors;
            boolean showDetails = snap.hasNativeErrors
                && snap.notebookObjectId != null
                && !snap.notebookObjectId.isEmpty();
            detailsBtn.setVisibility(showDetails ? View.VISIBLE : View.GONE);
            copyErrBtn.setVisibility(hasError ? View.VISIBLE : View.GONE);
            if (hasError) {
                copyErrBtn.setText("Copy Error");
                StringBuilder payload = new StringBuilder();
                payload.append(snap.headline);
                if (snap.location != null && !snap.location.isEmpty()) {
                    payload.append(" (").append(snap.location).append(")");
                }
                if (snap.lastSynced != null && !snap.lastSynced.isEmpty()) {
                    payload.append("\nLast synced: ").append(snap.lastSynced);
                }
                if (snap.detail != null && !snap.detail.isEmpty()) {
                    payload.append("\n").append(snap.detail);
                }
                copyPayloadHolder[0] = payload.toString();
            } else {
                copyPayloadHolder[0] = null;
            }

            if (snap.state == BetterPageBridge.SYNC_ACTIVE) {
                syncBtn.setVisibility(View.VISIBLE);
                syncBtn.setEnabled(false);
                syncBtn.setAlpha(0.55f);
                syncBtn.setText("Syncing…");
            } else if (snap.canSyncNow) {
                syncBtn.setVisibility(View.VISIBLE);
                syncBtn.setEnabled(true);
                syncBtn.setAlpha(1f);
                syncBtn.setText(
                    (snap.state == BetterPageBridge.SYNC_ERROR || snap.state == BetterPageBridge.SYNC_CONFLICT)
                        ? "Retry Sync" : "Sync Now"
                );
            } else {
                syncBtn.setVisibility(View.GONE);
            }
        };

        detailsBtn.setOnClickListener(v -> {
            popup.dismiss();
            BetterPageBridge.openNativeSyncErrors(activity, notebookIdHolder[0]);
        });
        copyErrBtn.setOnClickListener(v -> {
            String text = copyPayloadHolder[0];
            if (text == null || text.isEmpty()) return;
            try {
                ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("OneNote Sync Error", text));
                    copyErrBtn.setText("Copied!");
                    copyErrBtn.postDelayed(() -> {
                        if (popup.isShowing()) copyErrBtn.setText("Copy Error");
                    }, 1500L);
                }
            } catch (Throwable ignored) {}
        });
        syncBtn.setOnClickListener(v -> BetterPageBridge.triggerManualSync(activity));

        final BetterPageBridge.SyncListener listener = state -> {
            if (popup.isShowing()) {
                render.run();
            }
        };
        BetterPageBridge.addSyncListener(listener);
        popup.setOnDismissListener(() -> BetterPageBridge.removeSyncListener(listener));

        BetterPageBridge.SyncSnapshot initial = BetterPageBridge.refreshNativeSyncState(activity);
        if (initial.state == BetterPageBridge.SYNC_PENDING && initial.canSyncNow) {
            BetterPageBridge.triggerManualSync(activity);
        }
        render.run();

        TablePopups.showAnchored(popup, root, anchor, false);
        return popup;
    }
}
