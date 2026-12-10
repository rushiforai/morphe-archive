/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketVipDialog.java
// Java / Android API 26+ / VIP Friends Incoming Auto-Save selector bottom sheet

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Set;

/**
 * Interactive VIP Friends checklist letting users star friends whose incoming Moments are
 * automatically archived in full resolution to {@code DCIM/Locket/VIP}.
 */
final class LocketVipDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final Runnable onChanged;
    private LinearLayout friendsListContainer;
    private TextView summaryView;

    LocketVipDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.ui = new LocketSheetComponents(theme);
        this.onChanged = onChanged;
        LocketFriendMuteStore.init(activity);
        LocketVipStore.init(activity);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
        populateFriends();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, false);
    }

    @Override
    protected void onStop() {
        LocketPatchesEntry.unregisterDialog(this);
        super.onStop();
    }

    private void buildUi() {
        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setBackgroundColor(LocketTheme.COLOR_BACKDROP);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        sheetLp.gravity = Gravity.BOTTOM;
        sheetLp.topMargin = theme.dp(88);
        sheet.setLayoutParams(sheetLp);

        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottomInset = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                    ? insets.getInsets(WindowInsets.Type.systemBars()).bottom
                    : legacyBottomInset(insets);
            sheet.setPadding(0, 0, 0, Math.max(bottomInset, theme.dp(24)));
            return insets;
        });
        sheet.setPadding(0, 0, 0, theme.dp(24));

        sheet.addView(ui.buildGrabber());

        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(8), theme.dp(16), theme.dp(8));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("Danh sách VIP tự động lưu ảnh", "VIP Friends Auto-Save"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        View closeBtn = ui.buildIconBadge(
                "ic_close_v2", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08, theme.dp(32), theme.dp(15));
        closeBtn.setOnClickListener(v -> dismiss());
        header.addView(closeBtn);
        sheet.addView(header);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));

        LinearLayout topCard = ui.buildCard();
        topCard.setPadding(theme.dp(16), theme.dp(12), theme.dp(16), theme.dp(12));
        summaryView = new TextView(hostActivity);
        summaryView.setTextColor(LocketTheme.COLOR_GOLD);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        summaryView.setTypeface(theme.fontBold);
        topCard.addView(summaryView);

        TextView desc = new TextView(hostActivity);
        desc.setText(LocketI18n.tr(
                "Ảnh & video mới từ bạn bè gắn sao VIP sẽ tự động tải về DCIM/Locket/VIP mà không lưu trùng.",
                "New photos & videos from starred VIP friends auto-download to DCIM/Locket/VIP with deduplication."
        ));
        desc.setTextColor(LocketTheme.COLOR_WHITE_60);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        desc.setTypeface(theme.fontMedium);
        desc.setPadding(0, theme.dp(4), 0, theme.dp(10));
        topCard.addView(desc);

        TextView syncBtn = new TextView(hostActivity);
        syncBtn.setText(LocketI18n.tr("Quét & Tự lưu khoảnh khắc VIP ngay", "Sync & Archive VIP Moments Now"));
        syncBtn.setTextColor(0xFF121212);
        syncBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        syncBtn.setTypeface(theme.fontBold);
        syncBtn.setGravity(Gravity.CENTER);
        syncBtn.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(LocketTheme.COLOR_GOLD);
        btnBg.setCornerRadius(theme.dp(12));
        syncBtn.setBackground(btnBg);
        syncBtn.setOnClickListener(v -> {
            LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.AUTO_SAVE_VIP_MOMENTS, true);
            LocketBulkSaveManager.requestMomentIndexFromJs(null);
            Toast.makeText(
                    hostActivity,
                    LocketI18n.tr("Đang quét khoảnh khắc từ bạn bè VIP...", "Scanning feed for VIP moments..."),
                    Toast.LENGTH_SHORT
            ).show();
            if (onChanged != null) onChanged.run();
        });
        topCard.addView(syncBtn);
        content.addView(topCard);

        friendsListContainer = ui.buildCard();
        ui.addSection(content, LocketI18n.tr("CHỌN BẠN BÈ VIP", "SELECT VIP FRIENDS"), friendsListContainer);

        scroll.addView(content);
        sheet.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        backdrop.addView(sheet);
        setContentView(backdrop);
    }

    private void populateFriends() {
        friendsListContainer.removeAllViews();
        Set<String> vipSet = LocketVipStore.getVipUidsSnapshot();
        int savedCount = LocketVipStore.getSavedVipCount();
        summaryView.setText(LocketI18n.tr(
                vipSet.size() + " bạn VIP  •  Đã tự lưu " + savedCount + " khoảnh khắc",
                vipSet.size() + " VIP friend(s)  •  " + savedCount + " moments archived"
        ));

        List<LocketFriendMuteStore.FriendEntry> friends = LocketFriendMuteStore.getAllFriends(hostActivity);
        if (friends.isEmpty()) {
            TextView empty = new TextView(hostActivity);
            empty.setText(LocketI18n.tr(
                    "Chưa có danh sách bạn bè trong bộ nhớ đệm. Hãy lướt Lịch sử Locket 1 lần rồi mở lại mục này!",
                    "No cached friend list yet. Scroll your Locket History once, then reopen this menu!"
            ));
            empty.setTextColor(LocketTheme.COLOR_WHITE_60);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            empty.setTypeface(theme.fontMedium);
            empty.setPadding(theme.dp(16), theme.dp(18), theme.dp(16), theme.dp(18));
            friendsListContainer.addView(empty);
            return;
        }

        for (int i = 0; i < friends.size(); i++) {
            final LocketFriendMuteStore.FriendEntry friend = friends.get(i);
            final boolean isVip = vipSet.contains(friend.uid);
            if (i > 0) {
                View div = new View(hostActivity);
                div.setBackgroundColor(LocketTheme.COLOR_WHITE_06);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, theme.dp(1)));
                dlp.leftMargin = theme.dp(16);
                friendsListContainer.addView(div, dlp);
            }
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(theme.dp(16), theme.dp(12), theme.dp(16), theme.dp(12));
            row.setBackground(theme.buildRowRipple());

            LinearLayout textCol = new LinearLayout(hostActivity);
            textCol.setOrientation(LinearLayout.VERTICAL);
            TextView nameView = new TextView(hostActivity);
            nameView.setText(friend.displayLabel());
            nameView.setTextColor(isVip ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE);
            nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            nameView.setTypeface(theme.fontSemibold);
            textCol.addView(nameView);

            String cleanUsername = friend.username != null ? friend.username.trim() : "";
            if (!cleanUsername.isEmpty() && !"null".equalsIgnoreCase(cleanUsername)) {
                TextView sub = new TextView(hostActivity);
                sub.setText("@" + cleanUsername);
                sub.setTextColor(LocketTheme.COLOR_WHITE_50);
                sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                sub.setTypeface(theme.fontMedium);
                textCol.addView(sub);
            }
            row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView badge = new TextView(hostActivity);
            badge.setText(isVip ? "★ VIP" : LocketI18n.tr("Chọn", "Add"));
            badge.setTextColor(isVip ? 0xFF121212 : LocketTheme.COLOR_WHITE_60);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            badge.setTypeface(theme.fontBold);
            badge.setPadding(theme.dp(12), theme.dp(6), theme.dp(12), theme.dp(6));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setCornerRadius(theme.dp(10));
            badgeBg.setColor(isVip ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_08);
            badge.setBackground(badgeBg);
            row.addView(badge);

            row.setOnClickListener(v -> {
                LocketVipStore.setVip(hostActivity, friend.uid, !isVip);
                populateFriends();
                if (onChanged != null) onChanged.run();
            });
            friendsListContainer.addView(row);
        }
    }

    @SuppressWarnings("deprecation")
    private static int legacyBottomInset(WindowInsets insets) {
        return insets.getSystemWindowInsetBottom();
    }
}
