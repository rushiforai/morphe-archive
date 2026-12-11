package com.zing.zalo.patch;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.zing.zalo.ui.settings.widget.ListItemSetting;
import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

public final class ZaloTweaksUI {
    private static final String ENTRY_TAG = "zalo_tweaks_entry";
    private static final String SEEN_TOGGLE_TAG = "zalo_tweaks_seen_toggle";

    private static final WeakHashMap<View, int[]> sCollapsedFeedCards = new WeakHashMap<View, int[]>();
    private static WeakReference<ImageView> sSeenToggleIconRef;
    private static WeakReference<View> sSeenToggleBtnRef;
    private static WeakReference<Toast> sLastToastRef;

    private ZaloTweaksUI() {
    }

    public static void attachNearPrivacy(View privacyRow) {
        if (privacyRow == null) {
            return;
        }
        try {
            ViewParent parent = privacyRow.getParent();
            if (!(parent instanceof ViewGroup)) {
                return;
            }
            ViewGroup container = (ViewGroup) parent;
            if (container.findViewWithTag(ENTRY_TAG) != null) {
                return;
            }
            Context ctx = privacyRow.getContext();
            ListItemSetting row = createSettingsEntryRow(ctx, true);
            Drawable bg = privacyRow.getBackground();
            if (bg != null && bg.getConstantState() != null) {
                row.setBackground(bg.getConstantState().newDrawable(ctx.getResources()).mutate());
            }
            int idx = container.indexOfChild(privacyRow);
            if (idx >= 0) {
                container.addView(row, idx + 1);
            } else {
                container.addView(row);
            }
        } catch (Throwable t) {
            ZaloBugLog.e("ZaloTweaksUI", "attachNearPrivacy failed", t);
        }
    }

    public static void attachToSettings(LinearLayout container) {
        if (container == null || container.findViewWithTag(ENTRY_TAG) != null) {
            return;
        }
        try {
            Context ctx = container.getContext();
            ListItemSetting row = createSettingsEntryRow(ctx, false);

            View spacer = new View(ctx);
            spacer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(ctx, 8f)
            ));
            Drawable dividerBg = null;
            if (container.getChildCount() > 2) {
                Drawable sample = container.getChildAt(2).getBackground();
                if (sample != null && sample.getConstantState() != null) {
                    dividerBg = sample.getConstantState().newDrawable(ctx.getResources()).mutate();
                }
            }
            if (dividerBg != null) {
                spacer.setBackground(dividerBg);
            } else {
                spacer.setBackgroundColor(isDarkMode(ctx) ? 0xFF1E1E1E : 0xFFF3F4F6);
            }

            int insertIdx = Math.max(0, container.getChildCount() - 2);
            container.addView(row, insertIdx);
            container.addView(spacer, insertIdx + 1);
        } catch (Throwable t) {
            ZaloBugLog.e("ZaloTweaksUI", "attachToSettings failed", t);
        }
    }

    private static ListItemSetting createSettingsEntryRow(Context ctx, boolean showDivider) {
        boolean vi = isVietnamese(ctx);
        ListItemSetting row = new ListItemSetting(ctx);
        row.onFinishInflate();
        row.setTag(ENTRY_TAG);
        row.setLayoutParams(new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        row.setTitle(vi ? "Tùy chỉnh Zalo" : "Zalo Tweaks");
        row.setSubtitle(vi
            ? "Ẩn mục, thanh tab, video & quyền riêng tư"
            : "Hide tabs, message boxes, video & read receipts");
        row.setShowChevronRight(true);
        row.x(showDivider);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTweaksDialog(v.getContext());
            }
        });
        return row;
    }

    public static void showTweaksDialog(final Context ctx) {
        if (ctx == null) {
            return;
        }
        try {
            showTweaksDialogInternal(ctx);
        } catch (Throwable t) {
            ZaloBugLog.e("ZaloTweaksUI", "showTweaksDialog failed", t);
        }
    }

    private static void showTweaksDialogInternal(final Context ctx) {
        // Ensure startup values are tracked before taking the open snapshot.
        ZaloTweaks.hideContactsTab();
        final Map<String, Boolean> openSnapshot = ZaloRestartTracker.snapshot();
        final boolean vi = isVietnamese(ctx);
        final ThemePalette p = ThemePalette.of(ctx);

        final Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        final Runnable closeWithRestartPrompt = new Runnable() {
            @Override
            public void run() {
                if (ZaloRestartTracker.changedSince(openSnapshot)) {
                    ZaloRestartTracker.showConfirmDialog(ctx, p.dark, new Runnable() {
                        @Override
                        public void run() {
                            dialog.dismiss();
                        }
                    });
                } else {
                    dialog.dismiss();
                }
            }
        };

        dialog.setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface d, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK && event != null && event.getAction() == KeyEvent.ACTION_UP) {
                    closeWithRestartPrompt.run();
                    return true;
                }
                return false;
            }
        });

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
        topBar.setPadding(dp(ctx, 8f), dp(ctx, 4f), dp(ctx, 16f), dp(ctx, 4f));
        topBar.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(ctx, 56f)
        ));

        TextView backBtn = new TextView(ctx);
        backBtn.setText("\u2190");
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        backBtn.setTextColor(p.title);
        backBtn.setGravity(Gravity.CENTER);
        backBtn.setMinimumWidth(dp(ctx, 48f));
        backBtn.setMinimumHeight(dp(ctx, 48f));
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeWithRestartPrompt.run();
            }
        });
        topBar.addView(backBtn);

        TextView headerTitle = new TextView(ctx);
        headerTitle.setText(vi ? "Tùy chỉnh Zalo" : "Zalo Tweaks");
        headerTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        headerTitle.setTypeface(Typeface.DEFAULT_BOLD);
        headerTitle.setTextColor(p.title);
        headerTitle.setPadding(dp(ctx, 8f), 0, 0, 0);
        topBar.addView(headerTitle);

        root.addView(topBar);
        root.addView(makeHairline(ctx, p.border));

        // Footer notice + Restart button (declared before switches so callbacks can toggle notice)
        final TextView restartNotice = new TextView(ctx);
        restartNotice.setText(vi
            ? "Khởi động lại Zalo để áp dụng thay đổi tab hoặc video."
            : "Restart Zalo to apply tab or video changes.");
        restartNotice.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        restartNotice.setTextColor(p.accent);
        restartNotice.setPadding(0, 0, 0, dp(ctx, 8f));
        restartNotice.setVisibility(ZaloRestartTracker.anyPending() ? View.VISIBLE : View.GONE);

        // Scrollable content
        ScrollView scroll = new ScrollView(ctx);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1.0f
        );
        scroll.setLayoutParams(scrollLp);

        LinearLayout content = new LinearLayout(ctx);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setLayoutParams(new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // Section 1: Messages list
        final boolean zStyleActive = ZaloTweaks.isZStylePatchActive();
        final boolean boxesActive = ZaloTweaks.isMediaAndBizBoxPatchActive();
        final boolean oaPatchActive = ZaloOABlocker.isPatchActive();
        if (zStyleActive || boxesActive || oaPatchActive) {
            content.addView(makeSectionHeader(
                ctx,
                vi ? "Danh sách tin nhắn" : "Messages list",
                vi ? "Áp dụng ngay lập tức" : "Applies immediately",
                p.accent,
                p.muted
            ));
            if (zStyleActive) {
                content.addView(makeToggleRow(
                    ctx,
                    ZaloTweaks.KEY_HIDE_ZSTYLE,
                    vi ? "Ẩn trò chuyện OA zStyle" : "Hide zStyle OA chat",
                    vi ? "zStyle \u2013 Phong c\u00e1ch Zalo" : "zStyle Official Account",
                    true,
                    false,
                    boxesActive || oaPatchActive,
                    restartNotice
                ));
            }
            if (boxesActive) {
                content.addView(makeToggleRow(
                    ctx,
                    ZaloTweaks.KEY_HIDE_MEDIA_BOX,
                    vi ? "Ẩn Media Box" : "Hide Media Box",
                    null,
                    true,
                    false,
                    true,
                    restartNotice
                ));
                content.addView(makeToggleRow(
                    ctx,
                    ZaloTweaks.KEY_HIDE_BIZ_BOX,
                    vi ? "Ẩn Business Box" : "Hide Business Box",
                    null,
                    true,
                    false,
                    oaPatchActive,
                    restartNotice
                ));
            }
            if (oaPatchActive) {
                final ListItemSetting[] oaRowRef = new ListItemSetting[1];
                ListItemSetting oaRow = makeActionRow(
                    ctx,
                    vi ? "Chặn tài khoản OA" : "Block Official Accounts",
                    ZaloOABlocker.getSummaryText(ctx),
                    false,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            ZaloOABlockerUI.showDialog(v.getContext(), new Runnable() {
                                @Override
                                public void run() {
                                    if (oaRowRef[0] != null) {
                                        oaRowRef[0].setSubtitle(ZaloOABlocker.getSummaryText(ctx));
                                    }
                                }
                            });
                        }
                    }
                );
                oaRowRef[0] = oaRow;
                content.addView(oaRow);
            }
            content.addView(makeSectionDivider(ctx, p.divider));
        }

        // Section 1b: Me tab
        if (ZaloTweaks.isMeTabItemsPatchActive()) {
            content.addView(makeSectionHeader(
                ctx,
                vi ? "Tab Cá nhân" : "Me tab",
                vi ? "Áp dụng khi mở lại tab hoặc khởi động lại" : "Applies when reopening tab or restarting",
                p.accent,
                p.muted
            ));
            content.addView(makeToggleRow(
                ctx,
                ZaloTweaks.KEY_HIDE_ZBUSINESS,
                vi ? "Ẩn mục zBusiness" : "Hide zBusiness",
                vi ? "Ẩn zBusiness & Công cụ kinh doanh" : "Hide zBusiness & Business Tools",
                false,
                false,
                true,
                restartNotice
            ));
            content.addView(makeToggleRow(
                ctx,
                ZaloTweaks.KEY_HIDE_ZCLOUD,
                vi ? "Ẩn mục zCloud" : "Hide zCloud",
                vi ? "Ẩn zCloud trong tab Cá nhân (giữ nguyên Cloud của tôi)" : "Hide zCloud in Me tab (keeps My Documents)",
                false,
                false,
                true,
                restartNotice
            ));
            content.addView(makeToggleRow(
                ctx,
                ZaloTweaks.KEY_HIDE_ME_ZSTYLE,
                vi ? "Ẩn mục zStyle" : "Hide zStyle",
                vi ? "Ẩn zStyle – Nổi bật trên Zalo và thẻ động trong tab Cá nhân" : "Hide zStyle & dynamic promo cards in Me tab",
                false,
                true,
                false,
                restartNotice
            ));
            content.addView(makeSectionDivider(ctx, p.divider));
        }

        // Section 2: Bottom bar
        content.addView(makeSectionHeader(
            ctx,
            vi ? "Thanh điều hướng dưới" : "Bottom navigation bar",
            vi ? "Khởi động lại Zalo để áp dụng" : "Restart Zalo to apply",
            p.accent,
            p.muted
        ));
        content.addView(makeToggleRow(
            ctx,
            ZaloTweaks.KEY_HIDE_TAB_CONTACTS,
            vi ? "Ẩn tab Danh bạ" : "Hide Contacts tab",
            null,
            false,
            true,
            true,
            restartNotice
        ));
        content.addView(makeToggleRow(
            ctx,
            ZaloTweaks.KEY_HIDE_TAB_DISCOVERY,
            vi ? "Ẩn tab Khám phá" : "Hide Discovery tab",
            null,
            false,
            true,
            true,
            restartNotice
        ));
        content.addView(makeToggleRow(
            ctx,
            ZaloTweaks.KEY_HIDE_TAB_TIMELINE,
            vi ? "Ẩn tab Nhật ký" : "Hide Timeline tab",
            null,
            false,
            true,
            false,
            restartNotice
        ));
        content.addView(makeSectionDivider(ctx, p.divider));

        // Section 3: Video & Feed
        content.addView(makeSectionHeader(
            ctx,
            vi ? "Video & Nhật ký" : "Video & Feed",
            null,
            p.accent,
            p.muted
        ));
        content.addView(makeToggleRow(
            ctx,
            ZaloTweaks.KEY_HIDE_ZALO_VIDEO,
            vi ? "Ẩn Zalo Video" : "Hide Zalo Video",
            vi ? "Khởi động lại Zalo để áp dụng" : "Restart Zalo to apply",
            false,
            true,
            true,
            restartNotice
        ));
        content.addView(makeToggleRow(
            ctx,
            ZaloTweaks.KEY_HIDE_FEED_CARDS,
            vi ? "Ẩn thẻ video & OA trên Nhật ký" : "Hide Newsfeed video & OA cards",
            vi ? "Áp dụng khi làm mới Nhật ký" : "Applies when Newsfeed refreshes",
            false,
            false,
            false,
            restartNotice
        ));
        content.addView(makeSectionDivider(ctx, p.divider));

        // Section 4: Privacy
        content.addView(makeSectionHeader(
            ctx,
            vi ? "Quyền riêng tư" : "Privacy",
            vi ? "Áp dụng ngay lập tức" : "Applies immediately",
            p.accent,
            p.muted
        ));
        content.addView(makeToggleRow(
            ctx,
            ZaloTweaks.KEY_HIDE_MY_SEEN,
            vi ? "Ẩn trạng thái Đã xem của tôi" : "Hide my Seen status",
            vi
                ? "Giữ cài đặt Đã xem gốc của Zalo BẬT để vẫn thấy của người khác"
                : "Keep stock Zalo Seen setting ON so you still see others' status",
            false,
            false,
            false,
            restartNotice
        ));
        content.addView(makeSectionDivider(ctx, p.divider));

        // Section 5: Updates & Debugging
        final String bundleVersion = ZaloBuildInfo.version();
        content.addView(makeSectionHeader(
            ctx,
            vi ? "Cập nhật & Gỡ lỗi" : "Updates & Debugging",
            null,
            p.accent,
            p.muted
        ));
        content.addView(makeCustomToggleRow(
            ctx,
            vi ? "Thông báo bản vá mới" : "New patch notifications",
            vi ? "Tự động kiểm tra mỗi 24 giờ" : "Auto-check every 24 hours",
            ZaloUpdateChecker.isAutoCheckEnabled(ctx),
            true,
            new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    ZaloUpdateChecker.setAutoCheckEnabled(buttonView.getContext(), isChecked);
                }
            }
        ));
        content.addView(makeActionRow(
            ctx,
            vi ? "Kiểm tra cập nhật ngay" : "Check for updates now",
            vi ? "Phiên bản hiện tại: v" + bundleVersion : "Current version: v" + bundleVersion,
            true,
            new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ZaloUpdateChecker.checkNow(v.getContext());
                }
            }
        ));
        content.addView(makeCustomToggleRow(
            ctx,
            vi ? "Ghi nhật ký lỗi" : "Enable bug log",
            vi ? "Chỉ lưu lỗi và sự cố cục bộ, không chứa tin nhắn" : "Stores errors and crashes locally, no chat data",
            ZaloBugLog.isEnabled(ctx),
            true,
            new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    ZaloBugLog.setEnabled(buttonView.getContext(), isChecked);
                }
            }
        ));
        content.addView(makeActionRow(
            ctx,
            vi ? "Xuất nhật ký lỗi" : "Export bug log",
            null,
            true,
            new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ZaloBugLog.exportLog(v.getContext());
                }
            }
        ));
        content.addView(makeActionRow(
            ctx,
            vi ? "Xóa nhật ký lỗi" : "Clear bug log",
            null,
            false,
            new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ZaloBugLog.clearLog(v.getContext());
                }
            }
        ));

        scroll.addView(content);
        root.addView(scroll);

        // Footer
        root.addView(makeHairline(ctx, p.border));
        LinearLayout footer = new LinearLayout(ctx);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setPadding(dp(ctx, 16f), dp(ctx, 12f), dp(ctx, 16f), dp(ctx, 14f));
        footer.setBackgroundColor(p.bg);
        footer.addView(restartNotice);

        Button restartBtn = makeRoundedButton(
            ctx,
            vi ? "Khởi động lại Zalo" : "Restart Zalo",
            p.accent,
            Color.WHITE,
            24f
        );
        restartBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        restartBtn.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(ctx, 44f)
        ));
        restartBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                ZaloTweaks.restartApp(v.getContext());
            }
        });
        footer.addView(restartBtn);

        TextView versionLabel = new TextView(ctx);
        versionLabel.setText("Zalo Tweaks v" + bundleVersion);
        versionLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        versionLabel.setTextColor(p.muted);
        versionLabel.setGravity(Gravity.CENTER);
        versionLabel.setPadding(0, dp(ctx, 8f), 0, 0);
        footer.addView(versionLabel);

        root.addView(footer);

        dialog.setContentView(root);
        dialog.show();

        Window win = dialog.getWindow();
        if (win != null) {
            win.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            win.setBackgroundDrawable(new ColorDrawable(p.bg));
            styleSystemBars(win, p);
        }
    }

    static View makeSectionHeader(Context ctx, String title, String hint, int titleColor, int hintColor) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(ctx, 16f), dp(ctx, 14f), dp(ctx, 16f), dp(ctx, 4f));

        TextView tv = new TextView(ctx);
        tv.setText(title);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(titleColor);
        box.addView(tv);

        if (hint != null) {
            TextView sub = new TextView(ctx);
            sub.setText(hint);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            sub.setTextColor(hintColor);
            sub.setPadding(0, dp(ctx, 2f), 0, 0);
            box.addView(sub);
        }
        return box;
    }

    private static ListItemSetting makeToggleRow(
        final Context ctx,
        final String key,
        String title,
        String subtitle,
        final boolean liveRefresh,
        final boolean needsRestart,
        boolean showDivider,
        final TextView restartNotice
    ) {
        return makeCustomToggleRow(
            ctx,
            title,
            subtitle,
            ZaloTweaks.get(key),
            showDivider,
            new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    ZaloTweaks.set(ctx, key, isChecked);
                    if (liveRefresh) {
                        ZaloTweaks.refreshMessagesList();
                    }
                    if (restartNotice != null) {
                        restartNotice.setVisibility(ZaloRestartTracker.anyPending() ? View.VISIBLE : View.GONE);
                    }
                }
            }
        );
    }

    static ListItemSetting makeCustomToggleRow(
        Context ctx,
        String title,
        String subtitle,
        boolean checked,
        boolean showDivider,
        CompoundButton.OnCheckedChangeListener listener
    ) {
        ListItemSetting item = new ListItemSetting(ctx);
        item.onFinishInflate();
        item.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        item.setTitle(title);
        if (subtitle != null) {
            item.setSubtitle(subtitle);
        }
        item.setShowChevronRight(false);
        item.setSwitch(checked);
        item.x(showDivider);
        item.setCheckedChangeListener(listener);
        return item;
    }

    static ListItemSetting makeActionRow(
        Context ctx,
        String title,
        String subtitle,
        boolean showDivider,
        View.OnClickListener onClick
    ) {
        ListItemSetting item = new ListItemSetting(ctx);
        item.onFinishInflate();
        item.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        item.setTitle(title);
        if (subtitle != null) {
            item.setSubtitle(subtitle);
        }
        item.setShowChevronRight(true);
        item.x(showDivider);
        item.setOnClickListener(onClick);
        return item;
    }

    static Button makeRoundedButton(Context ctx, String label, int bgColor, int fgColor, float radiusDp) {
        Button b = new Button(ctx);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(fgColor);
        b.setPadding(dp(ctx, 14f), 0, dp(ctx, 14f), 0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        gd.setCornerRadius(dp(ctx, radiusDp));
        b.setBackground(gd);
        return b;
    }

    static View makeSectionDivider(Context ctx, int color) {
        View v = new View(ctx);
        v.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(ctx, 8f)
        ));
        v.setBackgroundColor(color);
        return v;
    }

    static View makeHairline(Context ctx, int color) {
        View v = new View(ctx);
        v.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            1
        ));
        v.setBackgroundColor(color);
        return v;
    }

    public static void attachSeenQuickToggle(LinearLayout menu) {
        if (menu == null) {
            return;
        }
        try {
            View existing = menu.findViewWithTag(SEEN_TOGGLE_TAG);
            if (existing != null) {
                onSeenToggleChanged();
                return;
            }
            Context ctx = menu.getContext();
            FrameLayout btn = new FrameLayout(ctx);
            btn.setTag(SEEN_TOGGLE_TAG);
            btn.setClickable(true);
            btn.setFocusable(true);
            btn.setLayoutParams(new LinearLayout.LayoutParams(
                dp(ctx, 44f),
                ViewGroup.LayoutParams.MATCH_PARENT
            ));

            ImageView iconView = new ImageView(ctx);
            iconView.setImageDrawable(new EyeToggleDrawable(ctx));
            FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(
                dp(ctx, 34f),
                dp(ctx, 34f)
            );
            iconLp.gravity = Gravity.CENTER;
            btn.addView(iconView, iconLp);

            sSeenToggleBtnRef = new WeakReference<View>(btn);
            sSeenToggleIconRef = new WeakReference<ImageView>(iconView);
            updateSeenToggleVisuals(btn, iconView, ZaloTweaks.hideMySeen());

            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Context clickCtx = v.getContext();
                    boolean next = !ZaloTweaks.hideMySeen();
                    ZaloTweaks.set(clickCtx, ZaloTweaks.KEY_HIDE_MY_SEEN, next);
                    showShortToast(
                        clickCtx,
                        isVietnamese(clickCtx)
                            ? (next ? "Đã ẩn trạng thái Đã xem" : "Đã hiện trạng thái Đã xem")
                            : (next ? "Seen status hidden" : "Seen status visible")
                    );
                }
            });

            menu.addView(btn, 0);
        } catch (Throwable t) {
            ZaloBugLog.e("ZaloTweaksUI", "attachSeenQuickToggle failed", t);
        }
    }

    static void showShortToast(final Context ctx, final String text) {
        if (ctx == null || text == null) {
            return;
        }
        Runnable task = new Runnable() {
            @Override
            public void run() {
                Toast prev = sLastToastRef != null ? sLastToastRef.get() : null;
                if (prev != null) {
                    prev.cancel();
                }
                Toast toast = Toast.makeText(ctx, text, Toast.LENGTH_SHORT);
                sLastToastRef = new WeakReference<Toast>(toast);
                toast.show();
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
        } else {
            new Handler(Looper.getMainLooper()).post(task);
        }
    }

    public static void onSeenToggleChanged() {
        final View btn = sSeenToggleBtnRef != null ? sSeenToggleBtnRef.get() : null;
        final ImageView icon = sSeenToggleIconRef != null ? sSeenToggleIconRef.get() : null;
        if (icon == null) {
            return;
        }
        final boolean hidden = ZaloTweaks.hideMySeen();
        icon.post(new Runnable() {
            @Override
            public void run() {
                updateSeenToggleVisuals(btn, icon, hidden);
            }
        });
    }

    private static void updateSeenToggleVisuals(View btn, ImageView icon, boolean hidden) {
        if (icon != null && icon.getDrawable() instanceof EyeToggleDrawable) {
            ((EyeToggleDrawable) icon.getDrawable()).setHidden(hidden);
        }
        if (btn != null) {
            boolean vi = isVietnamese(btn.getContext());
            btn.setContentDescription(vi
                ? (hidden ? "Ẩn trạng thái Đã xem: BẬT" : "Ẩn trạng thái Đã xem: TẮT")
                : (hidden ? "Hide Seen status: ON" : "Hide Seen status: OFF"));
        }
    }

    private static final class EyeToggleDrawable extends Drawable {
        private final float density;
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path eyePath = new Path();
        private final RectF bgRect = new RectF();
        private boolean hidden;

        EyeToggleDrawable(Context ctx) {
            this.density = ctx.getResources().getDisplayMetrics().density;
            this.bgPaint.setStyle(Paint.Style.FILL);
            this.strokePaint.setStyle(Paint.Style.STROKE);
            this.strokePaint.setStrokeCap(Paint.Cap.ROUND);
            this.strokePaint.setStrokeJoin(Paint.Join.ROUND);
            this.strokePaint.setStrokeWidth(1.9f * this.density);
            this.fillPaint.setStyle(Paint.Style.FILL);
        }

        void setHidden(boolean hidden) {
            if (this.hidden != hidden) {
                this.hidden = hidden;
                invalidateSelf();
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            int w = b.width();
            int h = b.height();
            if (w <= 0 || h <= 0) {
                return;
            }
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float size = Math.min(w, h);

            if (hidden) {
                float inset = 2f * density;
                bgRect.set(b.left + inset, b.top + inset, b.right - inset, b.bottom - inset);
                bgPaint.setColor(0x38FFFFFF);
                canvas.drawRoundRect(bgRect, bgRect.width() * 0.5f, bgRect.height() * 0.5f, bgPaint);
            }

            float ew = size * 0.34f;
            float eh = size * 0.23f;
            eyePath.reset();
            eyePath.moveTo(cx - ew, cy);
            eyePath.quadTo(cx, cy - eh, cx + ew, cy);
            eyePath.quadTo(cx, cy + eh, cx - ew, cy);
            eyePath.close();

            int fg = hidden ? 0xFFFFFFFF : 0xA6FFFFFF;
            strokePaint.setColor(fg);
            canvas.drawPath(eyePath, strokePaint);

            if (hidden) {
                canvas.drawCircle(cx, cy, size * 0.085f, strokePaint);
                float slash = size * 0.25f;
                canvas.drawLine(cx - slash, cy - slash, cx + slash, cy + slash, strokePaint);
            } else {
                fillPaint.setColor(fg);
                canvas.drawCircle(cx, cy, size * 0.095f, fillPaint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            bgPaint.setAlpha(alpha);
            strokePaint.setAlpha(alpha);
            fillPaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            bgPaint.setColorFilter(colorFilter);
            strokePaint.setColorFilter(colorFilter);
            fillPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    static boolean isVietnamese(Context ctx) {
        if (ctx != null) {
            try {
                Configuration cfg = ctx.getResources().getConfiguration();
                Locale locale = Build.VERSION.SDK_INT >= 24 && !cfg.getLocales().isEmpty()
                    ? cfg.getLocales().get(0)
                    : cfg.locale;
                if (locale != null) {
                    return "vi".equalsIgnoreCase(locale.getLanguage());
                }
            } catch (Throwable ignored) {
            }
        }
        return "vi".equalsIgnoreCase(Locale.getDefault().getLanguage());
    }

    static boolean isDarkMode(Context ctx) {
        if (ctx != null) {
            try {
                ListItemSetting probe = new ListItemSetting(ctx);
                probe.onFinishInflate();
                TextView tv = findFirstTextView(probe);
                if (tv != null) {
                    int c = tv.getCurrentTextColor();
                    float lum = (0.299f * Color.red(c) + 0.587f * Color.green(c) + 0.114f * Color.blue(c)) / 255f;
                    return lum > 0.55f;
                }
            } catch (Throwable ignored) {
            }
            int night = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return night == Configuration.UI_MODE_NIGHT_YES;
        }
        return false;
    }

    private static TextView findFirstTextView(View view) {
        if (view instanceof TextView) {
            return (TextView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                TextView found = findFirstTextView(vg.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    static void styleSystemBars(Window win, ThemePalette p) {
        if (win == null || p == null) {
            return;
        }
        try {
            win.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            win.setStatusBarColor(p.bg);
            win.setNavigationBarColor(p.bg);
            View decor = win.getDecorView();
            if (decor != null && Build.VERSION.SDK_INT >= 23) {
                int flags = decor.getSystemUiVisibility();
                if (!p.dark) {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    if (Build.VERSION.SDK_INT >= 26) {
                        flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    }
                } else {
                    flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    if (Build.VERSION.SDK_INT >= 26) {
                        flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    }
                }
                decor.setSystemUiVisibility(flags);
            }
        } catch (Throwable ignored) {
        }
    }

    static final class ThemePalette {
        final boolean dark;
        final int bg;
        final int cardBg;
        final int subtleBg;
        final int divider;
        final int border;
        final int title;
        final int body;
        final int muted;
        final int btnMutedBg;
        final int btnMutedFg;
        final int accent;
        final int pillBg;
        final int pillFg;
        final int danger;

        private ThemePalette(boolean dark) {
            this.dark = dark;
            this.bg = dark ? 0xFF16171A : 0xFFFFFFFF;
            this.cardBg = dark ? 0xFF1E2024 : 0xFFFFFFFF;
            this.subtleBg = dark ? 0xFF26292E : 0xFFF5F6F8;
            this.divider = dark ? 0xFF101113 : 0xFFF2F3F5;
            this.border = dark ? 0xFF2C2F36 : 0xFFE5E7EB;
            this.title = dark ? 0xFFF0F2F5 : 0xFF14171A;
            this.body = dark ? 0xFFD1D5DB : 0xFF374151;
            this.muted = dark ? 0xFF9AA0A6 : 0xFF6E7681;
            this.btnMutedBg = dark ? 0xFF2C2F36 : 0xFFEBEDF0;
            this.btnMutedFg = dark ? 0xFFE5E7EB : 0xFF1F2328;
            this.accent = 0xFF0068FF;
            this.pillBg = dark ? 0xFF1A3154 : 0xFFE8F1FF;
            this.pillFg = dark ? 0xFF60A5FA : 0xFF0068FF;
            this.danger = dark ? 0xFFEF5350 : 0xFFE53935;
        }

        static ThemePalette of(Context ctx) {
            return new ThemePalette(isDarkMode(ctx));
        }

        static ThemePalette fromDark(boolean dark) {
            return new ThemePalette(dark);
        }
    }

    public static void collapseFeedCard(View view, boolean zeroMinHeight) {
        if (view == null) {
            return;
        }
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        synchronized (sCollapsedFeedCards) {
            if (!sCollapsedFeedCards.containsKey(view)) {
                int origVis = view.getVisibility();
                sCollapsedFeedCards.put(view, new int[] {
                    origVis == View.GONE ? View.VISIBLE : origVis,
                    view.getMinimumHeight(),
                    lp != null ? 1 : 0,
                    lp != null ? lp.width : ViewGroup.LayoutParams.MATCH_PARENT,
                    lp != null ? lp.height : ViewGroup.LayoutParams.WRAP_CONTENT,
                });
            }
        }
        view.setVisibility(View.GONE);
        if (zeroMinHeight) {
            view.setMinimumHeight(0);
        }
        if (lp != null) {
            if (lp.width != 0 || lp.height != 0) {
                lp.width = 0;
                lp.height = 0;
                view.setLayoutParams(lp);
            }
        } else {
            view.setLayoutParams(new ViewGroup.LayoutParams(0, 0));
        }
    }

    public static void restoreFeedCard(View view) {
        if (view == null) {
            return;
        }
        int[] saved;
        synchronized (sCollapsedFeedCards) {
            saved = sCollapsedFeedCards.remove(view);
        }
        if (saved == null) {
            return;
        }
        view.setVisibility(saved[0]);
        view.setMinimumHeight(saved[1]);
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (lp != null) {
            lp.width = saved[2] == 1 ? saved[3] : ViewGroup.LayoutParams.MATCH_PARENT;
            lp.height = saved[2] == 1 ? saved[4] : ViewGroup.LayoutParams.WRAP_CONTENT;
            view.setLayoutParams(lp);
        }
    }

    static int dp(Context ctx, float dpValue) {
        return Math.round(dpValue * ctx.getResources().getDisplayMetrics().density);
    }
}
