/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketSearchVaultDialog.java
// Java / Android API 26+ / Studio #29: Offline Moment Search & Biometric-Gated Private Secret Vault

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.PersistableBundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Interactive Studio #29 uniting two offline archival tools:
 * <ol>
 *   <li><b>Offline Moment Search:</b> live keyword / friend / Photo-Video filter across cached {@code TAG_MOMENTS}.</li>
 *   <li><b>Private Secret Vault:</b> {@code .nomedia}-isolated app-private photo vault gated strictly behind
 *       {@link LocketAppLock#authenticateAction} biometric/PIN verification before viewing or exporting.</li>
 * </ol>
 */
final class LocketSearchVaultDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketVaultIO");
        t.setDaemon(true);
        return t;
    });
    private volatile boolean stopped;

    private boolean showingVaultTab;
    private boolean vaultUnlocked;
    private String activeFilter = LocketSecretVault.FILTER_ALL;
    private EditText searchInput;
    private TextView tabSearchBtn;
    private TextView tabVaultBtn;
    private LinearLayout filterRow;
    private final java.util.List<TextView> filterChips = new java.util.ArrayList<>();
    private final java.util.List<String> filterModes = new java.util.ArrayList<>();
    private LinearLayout vaultToolsRow;
    private TextView countLabel;
    private LinearLayout resultsContainer;

    LocketSearchVaultDialog(Activity activity, LocketTheme theme) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
        renderActiveTab();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, true);
        // Deferred JS moment index sync after dialog is visible (non-blocking).
        LocketBulkSaveManager.requestMomentIndexFromJs((totalMoments, myCount, friendsCount, authorUids) ->
                hostActivity.runOnUiThread(() -> {
                    if (isShowing() && !showingVaultTab) {
                        renderSearchResults();
                    }
                }));
    }

    @Override
    protected void onStop() {
        stopped = true;
        vaultUnlocked = false;
        updateSecureWindowFlag(false);
        worker.shutdown();
        LocketPatchesEntry.unregisterDialog(this);
        super.onStop();
    }

    private void buildUi() {
        int accent = LocketAccentColorEngine.getActiveAccentArgb();
        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setBackgroundColor(LocketTheme.COLOR_BACKDROP);
        backdrop.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable sheetBg = new GradientDrawable();
        sheetBg.setColor(LocketTheme.COLOR_SHEET_BG);
        float r = theme.dp(24);
        sheetBg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        sheet.setBackground(sheetBg);
        sheet.setOnClickListener(v -> {});
        final FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        sheetLp.topMargin = theme.dp(44);
        backdrop.addView(sheet, sheetLp);

        View handle = new View(hostActivity);
        GradientDrawable hBg = new GradientDrawable();
        hBg.setColor(0x4DFFFFFF);
        hBg.setCornerRadius(theme.dp(3));
        handle.setBackground(hBg);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(theme.dp(40), theme.dp(4));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.topMargin = theme.dp(10);
        hlp.bottomMargin = theme.dp(8);
        sheet.addView(handle, hlp);

        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(16), theme.dp(8));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("🔍 Tìm Kho Locket & Két Bí Mật", "🔍 Moment Search & Secret Vault"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView close = new TextView(hostActivity);
        close.setText("✕");
        close.setTextColor(LocketTheme.COLOR_WHITE_60);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        close.setPadding(theme.dp(10), theme.dp(4), theme.dp(6), theme.dp(4));
        close.setOnClickListener(v -> dismiss());
        header.addView(close);
        sheet.addView(header);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        LinearLayout body = new LinearLayout(hostActivity);
        body.setOrientation(LinearLayout.VERTICAL);
        final int baseBottomPad = theme.dp(34);
        body.setPadding(theme.dp(18), theme.dp(6), theme.dp(18), baseBottomPad);
        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int topInset = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout()).top
                    : insets.getSystemWindowInsetTop();
            int bottomInset = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.navigationBars() | WindowInsets.Type.ime()).bottom
                    : insets.getSystemWindowInsetBottom();
            int desiredTop = Math.max(theme.dp(32), topInset + theme.dp(18));
            if (sheetLp.topMargin != desiredTop) {
                sheetLp.topMargin = desiredTop;
                sheet.setLayoutParams(sheetLp);
            }
            body.setPadding(theme.dp(18), theme.dp(6), theme.dp(18), baseBottomPad + bottomInset);
            return insets;
        });

        // Two-tab bar: Search | Secret Vault
        LinearLayout tabBar = new LinearLayout(hostActivity);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabSearchBtn = buildTabBtn(LocketI18n.tr("🔍 Tìm Lịch Sử", "🔍 Search History"));
        tabSearchBtn.setOnClickListener(v -> {
            showingVaultTab = false;
            renderActiveTab();
        });
        LinearLayout.LayoutParams t1lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        t1lp.rightMargin = theme.dp(6);
        tabBar.addView(tabSearchBtn, t1lp);

        tabVaultBtn = buildTabBtn(LocketI18n.tr("🔐 Két Ảnh Bí Mật", "🔐 Secret Vault"));
        tabVaultBtn.setOnClickListener(v -> openVaultTabGated());
        tabBar.addView(tabVaultBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams tblp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tblp.bottomMargin = theme.dp(10);
        body.addView(tabBar, tblp);

        // Search input
        searchInput = new EditText(hostActivity);
        searchInput.setHint(LocketI18n.tr(
                "Tìm theo chú thích, tên bạn bè hoặc @username...",
                "Search caption, friend name, or @username..."));
        searchInput.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        searchInput.setTextColor(Color.WHITE);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        searchInput.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable sBg = new GradientDrawable();
        sBg.setColor(0xFF23232C);
        sBg.setCornerRadius(theme.dp(14));
        searchInput.setBackground(sBg);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                if (!showingVaultTab) renderSearchResults();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        LinearLayout.LayoutParams silp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        silp.bottomMargin = theme.dp(8);
        body.addView(searchInput, silp);

        // Filter chips row
        filterRow = new LinearLayout(hostActivity);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        addFilterChip(filterRow, LocketI18n.tr("Tất cả", "All"), LocketSecretVault.FILTER_ALL);
        addFilterChip(filterRow, LocketI18n.tr("📷 Chỉ Ảnh", "📷 Photos"), LocketSecretVault.FILTER_PHOTOS);
        addFilterChip(filterRow, LocketI18n.tr("🎬 Chỉ Video", "🎬 Videos"), LocketSecretVault.FILTER_VIDEOS);
        LinearLayout.LayoutParams frlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        frlp.bottomMargin = theme.dp(8);
        body.addView(filterRow, frlp);

        // Vault tools row
        vaultToolsRow = new LinearLayout(hostActivity);
        vaultToolsRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView importBtn = new TextView(hostActivity);
        importBtn.setText(LocketI18n.tr("+ Cất Ảnh Vào Két Bí Mật", "+ Import Photo to Secret Vault"));
        importBtn.setTextColor(Color.BLACK);
        importBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        importBtn.setTypeface(Typeface.DEFAULT_BOLD);
        importBtn.setGravity(Gravity.CENTER);
        importBtn.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable ibBg = new GradientDrawable();
        ibBg.setColor(accent);
        ibBg.setCornerRadius(theme.dp(12));
        importBtn.setBackground(ibBg);
        importBtn.setOnClickListener(v -> importPhotoToVault());
        vaultToolsRow.addView(importBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams vtlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vtlp.bottomMargin = theme.dp(8);
        body.addView(vaultToolsRow, vtlp);

        countLabel = new TextView(hostActivity);
        countLabel.setTextColor(LocketTheme.COLOR_WHITE_60);
        countLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = theme.dp(8);
        body.addView(countLabel, clp);

        resultsContainer = new LinearLayout(hostActivity);
        resultsContainer.setOrientation(LinearLayout.VERTICAL);
        body.addView(resultsContainer);

        scroll.addView(body);
        sheet.addView(scroll);
        setContentView(backdrop);
        LocketPatchesEntry.registerDialog(this);
    }

    private TextView buildTabBtn(String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(theme.dp(10), theme.dp(10), theme.dp(10), theme.dp(10));
        return tv;
    }

    private void addFilterChip(LinearLayout row, String label, String mode) {
        TextView tv = new TextView(hostActivity);
        tv.setText(label);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(theme.dp(10), theme.dp(7), theme.dp(10), theme.dp(7));
        filterChips.add(tv);
        filterModes.add(mode);
        styleFilterChip(tv, mode.equals(activeFilter));
        tv.setOnClickListener(v -> {
            activeFilter = mode;
            refreshFilterChips();
            renderSearchResults();
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.rightMargin = theme.dp(6);
        row.addView(tv, lp);
    }

    private void refreshFilterChips() {
        for (int i = 0; i < filterChips.size() && i < filterModes.size(); i++) {
            styleFilterChip(filterChips.get(i), filterModes.get(i).equals(activeFilter));
        }
    }

    private void styleFilterChip(TextView tv, boolean active) {
        int accent = LocketAccentColorEngine.getActiveAccentArgb();
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(active ? ((accent & 0x00FFFFFF) | 0x33000000) : 0xFF282834);
        bg.setCornerRadius(theme.dp(12));
        bg.setStroke(theme.dp(active ? 2 : 1), active ? accent : 0x26FFFFFF);
        tv.setBackground(bg);
        tv.setTextColor(active ? accent : Color.WHITE);
    }

    private void openVaultTabGated() {
        if (vaultUnlocked) {
            showingVaultTab = true;
            renderActiveTab();
            return;
        }
        // Fail CLOSED when device has no screen lock / biometric enrolled so private vault photos
        // are never exposed without OS-level authentication (independent of APP_CHAT_LOCK toggle).
        if (!LocketAppLock.isDeviceSecure(hostActivity)) {
            Toast.makeText(
                    hostActivity,
                    LocketI18n.tr(
                            "Cần bật Khóa màn hình (Vân tay/PIN) trên máy để mở Két Ảnh Bí Mật",
                            "Enable device Screen Lock (PIN/Biometric) to access Secret Photo Vault"),
                    Toast.LENGTH_LONG
            ).show();
            return;
        }
        LocketAppLock.authenticateUser(
                hostActivity,
                LocketI18n.tr("Mở Két Ảnh Bí Mật", "Unlock Secret Photo Vault"),
                LocketI18n.tr("Xác thực vân tay hoặc mã PIN để xem ảnh ẩn riêng tư", "Authenticate to access private vault photos"),
                () -> hostActivity.runOnUiThread(() -> {
                    if (stopped || !isShowing() || hostActivity.isFinishing() || hostActivity.isDestroyed()) return;
                    vaultUnlocked = true;
                    showingVaultTab = true;
                    renderActiveTab();
                }),
                () -> hostActivity.runOnUiThread(() -> {
                    if (hostActivity.isFinishing() || hostActivity.isDestroyed()) return;
                    Toast.makeText(
                            hostActivity,
                            LocketI18n.tr("Đã hủy xác thực Két Bí Mật", "Vault authentication cancelled"),
                            Toast.LENGTH_SHORT
                    ).show();
                })
        );
    }

    private void updateSecureWindowFlag(boolean protectVault) {
        Window w = getWindow();
        if (w == null) return;
        boolean keepSecure = protectVault
                || (!LocketPatchesSettings.isPaused()
                    && LocketPatchesSettings.isApplied(LocketPatchFeature.RECENTS_PRIVACY_SHIELD)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.RECENTS_PRIVACY_SHIELD));
        if (keepSecure) {
            w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        } else {
            w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    private void renderActiveTab() {
        updateSecureWindowFlag(showingVaultTab);
        int accent = LocketAccentColorEngine.getActiveAccentArgb();
        styleTab(tabSearchBtn, !showingVaultTab, accent);
        styleTab(tabVaultBtn, showingVaultTab, accent);
        searchInput.setVisibility(showingVaultTab ? View.GONE : View.VISIBLE);
        filterRow.setVisibility(showingVaultTab ? View.GONE : View.VISIBLE);
        vaultToolsRow.setVisibility(showingVaultTab ? View.VISIBLE : View.GONE);
        if (showingVaultTab) {
            renderVaultEntries();
        } else {
            renderSearchResults();
        }
    }

    private void styleTab(TextView tv, boolean active, int accent) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(active ? ((accent & 0x00FFFFFF) | 0x33000000) : 0xFF23232C);
        bg.setCornerRadius(theme.dp(12));
        bg.setStroke(theme.dp(active ? 2 : 1), active ? accent : 0x26FFFFFF);
        tv.setBackground(bg);
        tv.setTextColor(active ? accent : LocketTheme.COLOR_WHITE_60);
    }

    private void renderSearchResults() {
        resultsContainer.removeAllViews();
        String query = searchInput != null ? searchInput.getText().toString() : "";
        List<LocketBulkSaveManager.MomentItem> all = LocketBulkSaveManager.getIndexedMomentsSnapshot();
        List<LocketBulkSaveManager.MomentItem> matches = LocketSecretVault.searchMoments(all, query, activeFilter);
        countLabel.setText(LocketI18n.tr(
                "Tìm thấy " + matches.size() + " / " + all.size() + " Locket đã cache",
                "Found " + matches.size() + " / " + all.size() + " cached Moments"));
        if (matches.isEmpty()) {
            TextView empty = new TextView(hostActivity);
            empty.setText(LocketI18n.tr(
                    "Chưa có kết quả khớp. Mở bảng Lịch sử Locket để đồng bộ thêm bài viết.",
                    "No matching moments. Open Locket History to sync cached moments."));
            empty.setTextColor(LocketTheme.COLOR_WHITE_50);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            resultsContainer.addView(empty);
            return;
        }
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        int cap = Math.min(40, matches.size());
        for (int i = 0; i < cap; i++) {
            final LocketBulkSaveManager.MomentItem m = matches.get(i);
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
            GradientDrawable rBg = new GradientDrawable();
            rBg.setColor(0xFF212129);
            rBg.setCornerRadius(theme.dp(14));
            row.setBackground(rBg);

            String who = LocketFriendMuteStore.resolveDisplayName(hostActivity, m.authorUid);
            if (who == null || who.isEmpty()) who = (m.authorUid != null && !m.authorUid.isEmpty() ? m.authorUid : "Locket");
            boolean isVideo = m.videoUrl != null && !m.videoUrl.isEmpty();
            TextView t1 = new TextView(hostActivity);
            t1.setText((isVideo ? "🎬 " : "📷 ") + who + "  •  "
                    + (m.timestampMs > 0L ? fmt.format(new Date(m.timestampMs)) : ""));
            t1.setTextColor(LocketTheme.COLOR_GOLD);
            t1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            t1.setTypeface(Typeface.DEFAULT_BOLD);
            row.addView(t1);

            TextView t2 = new TextView(hostActivity);
            t2.setText((m.caption != null && !m.caption.isEmpty())
                    ? m.caption
                    : LocketI18n.tr("(Không có chú thích)", "(No caption)"));
            t2.setTextColor(Color.WHITE);
            t2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            t2.setMaxLines(2);
            row.addView(t2);

            row.setOnClickListener(v -> {
                if (m.caption != null && !m.caption.isEmpty()) {
                    ClipboardManager cm = (ClipboardManager) hostActivity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        ClipData clip = ClipData.newPlainText("Locket Caption", m.caption);
                        PersistableBundle extras = new PersistableBundle();
                        extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                        clip.getDescription().setExtras(extras);
                        cm.setPrimaryClip(clip);
                        Toast.makeText(hostActivity, LocketI18n.tr("Đã sao chép chú thích!", "Copied caption!"), Toast.LENGTH_SHORT).show();
                    }
                }
            });

            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = theme.dp(7);
            resultsContainer.addView(row, rlp);
        }
    }

    private void renderVaultEntries() {
        resultsContainer.removeAllViews();
        List<LocketSecretVault.VaultEntry> entries = LocketSecretVault.loadVaultEntries();
        countLabel.setText(LocketI18n.tr(
                "Két Bí Mật (.nomedia): " + entries.size() + " ảnh đang được bảo vệ",
                "Secret Vault (.nomedia): " + entries.size() + " private photo(s)"));
        if (entries.isEmpty()) {
            TextView empty = new TextView(hostActivity);
            empty.setText(LocketI18n.tr(
                    "Két đang trống. Bấm nút bên trên để cất ảnh riêng tư ẩn hoàn toàn khỏi Thư viện.",
                    "Vault is empty. Tap above to hide private photos completely from system Gallery."));
            empty.setTextColor(LocketTheme.COLOR_WHITE_50);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            resultsContainer.addView(empty);
            return;
        }
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault());
        for (final LocketSecretVault.VaultEntry e : entries) {
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(theme.dp(10), theme.dp(8), theme.dp(10), theme.dp(8));
            GradientDrawable rBg = new GradientDrawable();
            rBg.setColor(0xFF212129);
            rBg.setCornerRadius(theme.dp(14));
            row.setBackground(rBg);

            ImageView thumb = new ImageView(hostActivity);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            thumb.setBackgroundColor(0xFF1A1A22);
            final File vaultFile = new File(e.filePath);
            if (!stopped && !worker.isShutdown() && LocketSecretVault.isInsideVaultDir(hostActivity, vaultFile)) {
                worker.execute(() -> {
                    if (stopped) return;
                    final Bitmap bmp = LocketBitmapLoader.decodeOriented(vaultFile, 160);
                    if (bmp == null) return;
                    hostActivity.runOnUiThread(() -> {
                        if (stopped || !isShowing() || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                            if (!bmp.isRecycled()) bmp.recycle();
                            return;
                        }
                        thumb.setImageBitmap(bmp);
                    });
                });
            }
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(theme.dp(48), theme.dp(48));
            tlp.rightMargin = theme.dp(10);
            row.addView(thumb, tlp);

            LinearLayout col = new LinearLayout(hostActivity);
            col.setOrientation(LinearLayout.VERTICAL);
            TextView t1 = new TextView(hostActivity);
            t1.setText(e.label);
            t1.setTextColor(Color.WHITE);
            t1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            t1.setTypeface(Typeface.DEFAULT_BOLD);
            col.addView(t1);
            TextView t2 = new TextView(hostActivity);
            t2.setText(fmt.format(new Date(e.addedAtMs)));
            t2.setTextColor(LocketTheme.COLOR_WHITE_50);
            t2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            col.addView(t2);
            row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView del = new TextView(hostActivity);
            del.setText(LocketI18n.tr("Xóa", "Del"));
            del.setTextColor(0xFFFF6B6B);
            del.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            del.setTypeface(Typeface.DEFAULT_BOLD);
            del.setPadding(theme.dp(8), theme.dp(6), theme.dp(6), theme.dp(6));
            del.setOnClickListener(v -> {
                LocketSecretVault.deleteVaultEntry(hostActivity, e.id);
                renderVaultEntries();
            });
            row.addView(del);

            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = theme.dp(8);
            resultsContainer.addView(row, rlp);
        }
    }

    private void importPhotoToVault() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.setType("image/*");
        LocketResultActivity.launch(hostActivity, intent, (code, data) -> {
            if (stopped || worker.isShutdown() || code != Activity.RESULT_OK || data == null || data.getData() == null) return;
            // Open SAF InputStream synchronously before LocketResultActivity finishes (Android 15 safe).
            final InputStream openedIn;
            try {
                openedIn = hostActivity.getContentResolver().openInputStream(data.getData());
            } catch (Throwable t) {
                hostActivity.runOnUiThread(() -> {
                    if (!hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                        Toast.makeText(hostActivity,
                                LocketI18n.tr("Lỗi mở ảnh: " + t.getMessage(), "Photo open error: " + t.getMessage()),
                                Toast.LENGTH_SHORT).show();
                    }
                });
                return;
            }
            if (openedIn == null) return;
            worker.execute(() -> {
                try (InputStream in = openedIn) {
                    LocketSecretVault.importPhotoStreamToVault(hostActivity, in,
                            LocketI18n.tr("Ảnh bí mật", "Secret Photo"));
                    hostActivity.runOnUiThread(() -> {
                        if (stopped || !isShowing() || hostActivity.isFinishing() || hostActivity.isDestroyed()) return;
                        renderVaultEntries();
                        Toast.makeText(hostActivity, LocketI18n.tr("Đã cất vào Két Bí Mật!", "Saved to Secret Vault!"), Toast.LENGTH_SHORT).show();
                    });
                } catch (Throwable t) {
                    hostActivity.runOnUiThread(() -> {
                        if (!hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                            Toast.makeText(hostActivity,
                                    LocketI18n.tr("Lỗi lưu Két: " + t.getMessage(), "Vault error: " + t.getMessage()),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });
        });
    }
}
