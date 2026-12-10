package com.zing.zalo.patch;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.zing.zalo.ui.settings.widget.ListItemSetting;
import java.util.List;

public final class ZaloOABlockerUI {
    private ZaloOABlockerUI() {
    }

    public static void showDialog(final Context ctx, final Runnable onDismiss) {
        Activity activity = ZaloRestartTracker.activityOf(ctx);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onDismiss != null) {
                onDismiss.run();
            }
            return;
        }
        try {
            showDialogInternal(activity, onDismiss);
        } catch (Throwable t) {
            ZaloBugLog.e("ZaloOABlockerUI", "showDialog failed", t);
            if (onDismiss != null) {
                onDismiss.run();
            }
        }
    }

    private static void showDialogInternal(final Context ctx, final Runnable onDismiss) {
        final boolean vi = ZaloTweaksUI.isVietnamese(ctx);
        final ZaloTweaksUI.ThemePalette p = ZaloTweaksUI.ThemePalette.of(ctx);

        final Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (onDismiss != null) {
            dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface d) {
                    onDismiss.run();
                }
            });
        }

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(p.bg);
        root.setLayoutParams(new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));

        // Top bar
        LinearLayout topBar = new LinearLayout(ctx);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(ZaloTweaksUI.dp(ctx, 8f), ZaloTweaksUI.dp(ctx, 4f), ZaloTweaksUI.dp(ctx, 16f), ZaloTweaksUI.dp(ctx, 4f));
        topBar.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ZaloTweaksUI.dp(ctx, 56f)
        ));

        TextView backBtn = new TextView(ctx);
        backBtn.setText("\u2190");
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        backBtn.setTextColor(p.title);
        backBtn.setGravity(Gravity.CENTER);
        backBtn.setMinimumWidth(ZaloTweaksUI.dp(ctx, 48f));
        backBtn.setMinimumHeight(ZaloTweaksUI.dp(ctx, 48f));
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        topBar.addView(backBtn);

        TextView headerTitle = new TextView(ctx);
        headerTitle.setText(vi ? "Chặn tài khoản OA" : "Block Official Accounts");
        headerTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        headerTitle.setTypeface(Typeface.DEFAULT_BOLD);
        headerTitle.setTextColor(p.title);
        headerTitle.setPadding(ZaloTweaksUI.dp(ctx, 8f), 0, 0, 0);
        topBar.addView(headerTitle);

        root.addView(topBar);
        root.addView(ZaloTweaksUI.makeHairline(ctx, p.border));

        // Scrollable content
        ScrollView scroll = new ScrollView(ctx);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1.0f
        ));

        LinearLayout content = new LinearLayout(ctx);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setLayoutParams(new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        content.addView(ZaloTweaksUI.makeSectionHeader(
            ctx,
            vi ? "Chế độ lọc OA" : "OA filter mode",
            vi ? "Áp dụng cho Tin nhắn & thông báo" : "Applies to Messages & notifications",
            p.accent,
            p.muted
        ));

        final LinearLayout listContainer = new LinearLayout(ctx);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        final LinearLayout footer = new LinearLayout(ctx);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setBackgroundColor(p.bg);
        footer.addView(ZaloTweaksUI.makeHairline(ctx, p.border));

        LinearLayout footerInner = new LinearLayout(ctx);
        footerInner.setOrientation(LinearLayout.VERTICAL);
        footerInner.setPadding(ZaloTweaksUI.dp(ctx, 16f), ZaloTweaksUI.dp(ctx, 12f), ZaloTweaksUI.dp(ctx, 16f), ZaloTweaksUI.dp(ctx, 14f));
        final Button clearBtn = ZaloTweaksUI.makeRoundedButton(ctx, "", p.danger, Color.WHITE, 24f);
        clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        clearBtn.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ZaloTweaksUI.dp(ctx, 44f)
        ));
        footerInner.addView(clearBtn);
        footer.addView(footerInner);

        final ListItemSetting[] modeRowHolder = new ListItemSetting[1];

        final Runnable refreshFooter = new Runnable() {
            @Override
            public void run() {
                boolean hideAll = ZaloOABlocker.isHideAllMode();
                int count = hideAll ? ZaloOABlocker.getAllowedCount() : ZaloOABlocker.getBlockedCount();
                if (count > 0) {
                    footer.setVisibility(View.VISIBLE);
                    clearBtn.setText(hideAll
                        ? (vi ? "Xóa tất cả ngoại lệ (" + count + ")" : "Clear all exceptions (" + count + ")")
                        : (vi ? "Bỏ chặn tất cả OA (" + count + ")" : "Unblock all OAs (" + count + ")"));
                } else {
                    footer.setVisibility(View.GONE);
                }
            }
        };

        final Runnable rebuildList = new Runnable() {
            @Override
            public void run() {
                boolean hideAll = ZaloOABlocker.isHideAllMode();
                if (modeRowHolder[0] != null) {
                    modeRowHolder[0].setSubtitle(modeSubtitle(vi, hideAll));
                }

                listContainer.removeAllViews();
                listContainer.addView(ZaloTweaksUI.makeSectionHeader(
                    ctx,
                    hideAll
                        ? (vi ? "Tài khoản OA (bật để cho phép)" : "Official Accounts (ON = allowed)")
                        : (vi ? "Tài khoản OA (bật để chặn)" : "Official Accounts (ON = blocked)"),
                    hideAll
                        ? (vi ? "OA mới nhắn đến sẽ tự động bị ẩn cho tới khi bạn bật cho phép" : "New OAs are hidden automatically until allowed")
                        : (vi ? "Chỉ ẩn và tắt thông báo các OA bạn đã bật chặn" : "Only hides and mutes OAs you choose to block"),
                    p.accent,
                    p.muted
                ));

                List<ZaloOABlocker.OAEntry> entries = ZaloOABlocker.getKnownOAs();
                if (entries.isEmpty()) {
                    TextView empty = new TextView(ctx);
                    empty.setText(vi
                        ? "Chưa phát hiện tài khoản OA nào. Mở tab Tin nhắn để tự động nhận diện."
                        : "No Official Accounts detected yet. Open Messages tab to scan automatically.");
                    empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                    empty.setTextColor(p.muted);
                    empty.setPadding(
                        ZaloTweaksUI.dp(ctx, 16f),
                        ZaloTweaksUI.dp(ctx, 12f),
                        ZaloTweaksUI.dp(ctx, 16f),
                        ZaloTweaksUI.dp(ctx, 16f)
                    );
                    listContainer.addView(empty);
                } else {
                    int size = entries.size();
                    for (int i = 0; i < size; i++) {
                        final ZaloOABlocker.OAEntry entry = entries.get(i);
                        boolean checked = hideAll
                            ? ZaloOABlocker.isAllowed(entry.uid)
                            : ZaloOABlocker.isBlocked(entry.uid);
                        listContainer.addView(ZaloTweaksUI.makeCustomToggleRow(
                            ctx,
                            entry.displayName,
                            "ID: " + entry.uid,
                            checked,
                            i < size - 1,
                            new CompoundButton.OnCheckedChangeListener() {
                                @Override
                                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                                    if (ZaloOABlocker.isHideAllMode()) {
                                        ZaloOABlocker.setAllowed(buttonView.getContext(), entry.uid, isChecked);
                                    } else {
                                        ZaloOABlocker.setBlocked(buttonView.getContext(), entry.uid, isChecked);
                                    }
                                    refreshFooter.run();
                                }
                            }
                        ));
                    }
                }
                refreshFooter.run();
            }
        };

        ListItemSetting modeRow = ZaloTweaksUI.makeCustomToggleRow(
            ctx,
            vi ? "Ẩn tất cả OA (trừ ngoại lệ)" : "Hide all OAs (except allowlist)",
            modeSubtitle(vi, ZaloOABlocker.isHideAllMode()),
            ZaloOABlocker.isHideAllMode(),
            false,
            new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    ZaloOABlocker.setHideAllMode(buttonView.getContext(), isChecked);
                    rebuildList.run();
                }
            }
        );
        modeRowHolder[0] = modeRow;
        content.addView(modeRow);

        TextView tip = new TextView(ctx);
        tip.setText(vi
            ? "Mẹo: Nhấn giữ cuộc trò chuyện OA trong Tin nhắn rồi chọn \"Chặn OA này\" để chặn nhanh."
            : "Tip: Long-press any OA chat in Messages and tap \"Block this OA\".");
        tip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tip.setTextColor(p.muted);
        tip.setPadding(
            ZaloTweaksUI.dp(ctx, 16f),
            ZaloTweaksUI.dp(ctx, 4f),
            ZaloTweaksUI.dp(ctx, 16f),
            ZaloTweaksUI.dp(ctx, 12f)
        );
        content.addView(tip);
        content.addView(ZaloTweaksUI.makeSectionDivider(ctx, p.divider));
        content.addView(listContainer);

        clearBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Context clickCtx = v.getContext();
                if (ZaloOABlocker.isHideAllMode()) {
                    ZaloOABlocker.clearAllowed(clickCtx);
                } else {
                    ZaloOABlocker.clearBlocked(clickCtx);
                }
                rebuildList.run();
            }
        });

        rebuildList.run();

        scroll.addView(content);
        root.addView(scroll);
        root.addView(footer);

        dialog.setContentView(root);
        dialog.show();

        Window win = dialog.getWindow();
        if (win != null) {
            win.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            win.setBackgroundDrawable(new ColorDrawable(p.bg));
            ZaloTweaksUI.styleSystemBars(win, p);
        }
    }

    private static String modeSubtitle(boolean vi, boolean hideAll) {
        if (hideAll) {
            return vi
                ? "Đang bật: Mọi OA đều bị ẩn trừ các OA bạn cho phép bên dưới"
                : "Enabled: All OAs are hidden unless allowed below";
        }
        return vi
            ? "Đang tắt: Chỉ ẩn và tắt thông báo các OA bạn đánh dấu chặn"
            : "Disabled: Only hides and mutes OAs you explicitly block";
    }
}
