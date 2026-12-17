/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.KeyguardManager;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.ColorDrawable;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.CancellationSignal;
import android.os.PersistableBundle;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Native Aurora X0R fullscreen Studio dialog for browsing, searching, filtering per-thread,
 * previewing, playing, saving, and exporting recalled and edited Messenger messages (text, edit
 * history chains, photos, videos, voice notes, stickers, files, and links) with optional dedicated
 * Biometric/PIN vault lock. 100% Non-Root, Android API 26 compile-clean.
 */
final class MessengerRecalledVaultStudio {
    private static final int CRIMSON_BADGE = 0xFFE11D48;
    private static final int AMBER_BADGE = 0xFFD97706;
    private static final int CYAN_BADGE = 0xFF0284C7;
    private static final int VIOLET_BADGE = 0xFF7C3AED;
    private static final long VAULT_UNLOCK_GRACE_MS = 30_000L;
    private static volatile long lastVaultUnlockElapsedMs = 0L;

    private MessengerRecalledVaultStudio() {}

    static void show(final Activity activity, final MessengerSettingsUi ui, final Runnable onFeatureToggled) {
        show(activity, ui, onFeatureToggled, "");
    }

    static void show(
            final Activity activity,
            final MessengerSettingsUi ui,
            final Runnable onFeatureToggled,
            final String initialThreadFilter) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (MessengerSettings.isRecalledVaultLockEnabled() && !isVaultRecentlyUnlocked()) {
            authenticateVaultAccess(activity, () -> {
                lastVaultUnlockElapsedMs = SystemClock.elapsedRealtime();
                showUnlocked(activity, ui, onFeatureToggled, initialThreadFilter);
            });
            return;
        }
        showUnlocked(activity, ui, onFeatureToggled, initialThreadFilter);
    }

    private static boolean isVaultRecentlyUnlocked() {
        long ts = lastVaultUnlockElapsedMs;
        return ts > 0L && (SystemClock.elapsedRealtime() - ts) < VAULT_UNLOCK_GRACE_MS;
    }

    private static void authenticateVaultAccess(final Activity activity, final Runnable onUnlocked) {
        try {
            KeyguardManager km = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
            if (km != null && !km.isDeviceSecure()) {
                Toast.makeText(activity, MessengerI18n.t(
                        "Thiết bị chưa cài mã PIN/vân tay nên Kho sẽ mở trực tiếp.",
                        "No screen lock configured on device; opening Vault directly."), Toast.LENGTH_SHORT).show();
                onUnlocked.run();
                return;
            }
            if (Build.VERSION.SDK_INT >= 29) {
                Api29VaultAuth.prompt(activity, onUnlocked);
                return;
            }
            if (activity instanceof MessengerSettingsActivity) {
                ((MessengerSettingsActivity) activity).requestLegacyVaultKeyguard(onUnlocked);
                return;
            }
            Toast.makeText(activity, MessengerI18n.t(
                    "Vui lòng mở Kho từ Cài đặt Messenger X0R để xác thực PIN.",
                    "Please open Vault from Messenger X0R Settings for PIN verification."), Toast.LENGTH_SHORT).show();
        } catch (Throwable t) {
            MessengerLogger.w("Vault lock auth fallback failed: " + t.getMessage());
            Toast.makeText(activity, MessengerI18n.t(
                    "Không thể xác thực sinh trắc học/PIN để mở Kho.",
                    "Biometric/PIN verification failed to unlock Vault."), Toast.LENGTH_SHORT).show();
        }
    }

    @TargetApi(29)
    private static final class Api29VaultAuth {
        @SuppressWarnings("deprecation")
        static void prompt(final Activity activity, final Runnable onUnlocked) {
            BiometricPrompt.Builder b = new BiometricPrompt.Builder(activity)
                    .setTitle(MessengerI18n.t("Mở khóa Kho tin nhắn thu hồi", "Unlock Recalled Message Vault"))
                    .setSubtitle(MessengerI18n.t(
                            "Xác thực vân tay, khuôn mặt hoặc mã PIN thiết bị",
                            "Verify with biometrics or device PIN"));
            if (Build.VERSION.SDK_INT >= 30) {
                b.setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG
                                | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
            } else {
                b.setDeviceCredentialAllowed(true);
            }
            b.build().authenticate(
                    new CancellationSignal(),
                    activity.getMainExecutor(),
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            if (result != null && !activity.isFinishing() && !activity.isDestroyed()) {
                                onUnlocked.run();
                            }
                        }

                        @Override
                        public void onAuthenticationError(int errorCode, CharSequence errString) {
                            if (errString != null && errString.length() > 0 && !activity.isFinishing()) {
                                Toast.makeText(activity, errString, Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        }
    }

    private static void showUnlocked(
            final Activity activity,
            final MessengerSettingsUi ui,
            final Runnable onFeatureToggled,
            final String initialThreadFilter) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        final Dialog dialog = new Dialog(
                activity,
                ui.light ? android.R.style.Theme_Material_Light_NoActionBar : android.R.style.Theme_Material_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        final MediaPlayer[] activePlayer = new MediaPlayer[1];
        final String[] playingKey = new String[]{""};
        final String[] queryHolder = new String[]{""};
        final String[] categoryHolder = new String[]{MessengerRecalledVaultStore.CAT_ALL};
        final String[] threadFilterHolder = new String[]{initialThreadFilter != null ? initialThreadFilter.trim() : ""};

        final Runnable stopPlayer = () -> {
            if (activePlayer[0] != null) {
                try {
                    if (activePlayer[0].isPlaying()) activePlayer[0].stop();
                } catch (Throwable ignored) {}
                try { activePlayer[0].release(); } catch (Throwable ignored) {}
                activePlayer[0] = null;
            }
            playingKey[0] = "";
        };

        dialog.setOnDismissListener(d -> stopPlayer.run());

        LinearLayout root = ui.column();
        root.setBackgroundColor(ui.background);
        root.setPadding(ui.dp(16), ui.dp(14), ui.dp(16), ui.dp(16));

        // 1. Header bar
        LinearLayout header = ui.row();
        header.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout titleCol = ui.column();
        ui.add(titleCol, ui.text(
                MessengerI18n.t("Kho tin nhắn thu hồi", "Recalled Message Vault"), 21f, ui.text, true), 0);
        final TextView subtitleTv = ui.text("", 12.5f, ui.muted, false);
        ui.add(titleCol, subtitleTv, 2);
        header.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout closeBtn = ui.circleIconButton(
                MessengerVectorIcons.CLOSE, ui.muted,
                MessengerI18n.t("Đóng", "Close"),
                v -> {
                    stopPlayer.run();
                    try { dialog.dismiss(); } catch (Throwable ignored) {}
                });
        header.addView(closeBtn, new LinearLayout.LayoutParams(ui.dp(38), ui.dp(38)));
        ui.add(root, header, 0);

        // 2. Enable banner if master feature toggle is currently OFF
        final LinearLayout statusBannerSlot = ui.column();
        ui.add(root, statusBannerSlot, 10);

        // 3. Search input
        EditText searchBox = new EditText(activity);
        searchBox.setHint(MessengerI18n.t("Tìm người gửi, nội dung, loại tin...", "Search sender, text, or type..."));
        searchBox.setTextColor(ui.text);
        searchBox.setHintTextColor(ui.hint);
        searchBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        searchBox.setSingleLine(true);
        searchBox.setPadding(ui.dp(14), ui.dp(11), ui.dp(14), ui.dp(11));
        searchBox.setBackground(ui.shape(ui.surfaceElevated, ui.rimBorder, 14));
        ui.add(root, searchBox, 10);

        // 4. Category filter chips
        final MessengerSettingsUi.WrapFlowLayout chipFlow =
                new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
        ui.add(root, chipFlow, 10);

        // 4b. Per-Thread / Per-Sender horizontal filter chips
        HorizontalScrollView threadScroll = new HorizontalScrollView(activity);
        threadScroll.setHorizontalScrollBarEnabled(false);
        final LinearLayout threadChipRow = ui.row();
        threadScroll.addView(threadChipRow, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        ui.add(root, threadScroll, 8);

        // 5. Action toolbar (Export TXT / Export JSON / Clear all)
        MessengerSettingsUi.WrapFlowLayout toolFlow =
                new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
        Button exportTxtBtn = ui.pillChip(MessengerI18n.t("Xuất TXT", "Export TXT"), false);
        Button exportJsonBtn = ui.pillChip(MessengerI18n.t("Xuất JSON", "Export JSON"), false);
        Button clearAllBtn = ui.pillChip(MessengerI18n.t("Xóa tất cả", "Clear all"), false);
        toolFlow.addView(exportTxtBtn);
        toolFlow.addView(exportJsonBtn);
        toolFlow.addView(clearAllBtn);
        ui.add(root, toolFlow, 8);

        // 6. Scrollable entries container
        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        final LinearLayout listContainer = ui.column();
        listContainer.setPadding(0, ui.dp(4), 0, ui.dp(24));
        scroll.addView(listContainer, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scLp.topMargin = ui.dp(10);
        root.addView(scroll, scLp);

        final Runnable[] renderRef = new Runnable[1];
        renderRef[0] = () -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;

            int total = MessengerRecalledVaultStore.getCount();
            long mediaBytes = MessengerRecalledVaultStore.getMediaTotalBytes();
            subtitleTv.setText(MessengerI18n.t(
                    total + " tin đã lưu · Bộ nhớ media " + formatBytes(mediaBytes) + " (chỉ lưu cục bộ)",
                    total + " saved · Media cache " + formatBytes(mediaBytes) + " (on-device only)"));

            // Status banner when feature is OFF
            statusBannerSlot.removeAllViews();
            if (!MessengerSettings.isActive(MessengerPatchFeature.RECALLED_MESSAGE_VAULT)) {
                LinearLayout banner = ui.card();
                banner.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12));
                ui.add(banner, ui.text(MessengerI18n.t(
                        "Tính năng Chống thu hồi tin nhắn đang tắt. Bật lên để tự giữ tin nhắn, ảnh, thoại và nhãn dán bị thu hồi.",
                        "Recalled Message Vault is currently OFF. Enable it to keep recalled messages, photos, voice notes, and stickers."),
                        12.5f, ui.warning, false), 0);
                Button enableNow = ui.tonalButton(MessengerI18n.t("Bật Chống thu hồi ngay", "Enable Recalled Vault now"));
                enableNow.setOnClickListener(v -> {
                    MessengerSettings.setFeatureEnabled(MessengerPatchFeature.RECALLED_MESSAGE_VAULT, true);
                    if (onFeatureToggled != null) onFeatureToggled.run();
                    renderRef[0].run();
                });
                ui.add(banner, enableNow, 8);
                statusBannerSlot.addView(banner);
            }

            // Category chips (Liquid Glass Neon filter bar synced with chat CapsulePillSpan)
            chipFlow.removeAllViews();
            String[][] cats = {
                    {MessengerRecalledVaultStore.CAT_ALL, MessengerI18n.t("Tất cả", "All")},
                    {MessengerRecalledVaultStore.CAT_VIEW_ONCE, MessengerI18n.t("Xem 1 lần", "View-Once")},
                    {MessengerRecalledVaultStore.CAT_PHOTO, MessengerI18n.t("Ảnh", "Photo")},
                    {MessengerRecalledVaultStore.CAT_VIDEO, MessengerI18n.t("Video", "Video")},
                    {MessengerRecalledVaultStore.CAT_VOICE, MessengerI18n.t("Ghi âm", "Voice")},
                    {MessengerRecalledVaultStore.CAT_EDITED, MessengerI18n.t("Đã sửa", "Edited")},
                    {MessengerRecalledVaultStore.CAT_TEXT, MessengerI18n.t("Văn bản", "Text")},
                    {MessengerRecalledVaultStore.CAT_STICKER_FILE, MessengerI18n.t("Sticker & Tệp", "Sticker & File")}
            };
            int[] catAccents = {
                    CYAN_BADGE, CYAN_BADGE, CRIMSON_BADGE, VIOLET_BADGE,
                    CRIMSON_BADGE, AMBER_BADGE, CYAN_BADGE, VIOLET_BADGE
            };
            for (int i = 0; i < cats.length; i++) {
                final String[] c = cats[i];
                final boolean selected = c[0].equals(categoryHolder[0]);
                final int accent = catAccents[i];
                Button chip = ui.pillChip("● " + c[1], selected);
                if (selected) {
                    chip.setBackground(ui.shape(
                            MessengerSettingsUi.withAlpha(accent, ui.light ? 0x26 : 0x38),
                            MessengerSettingsUi.withAlpha(accent, 0xE6),
                            999));
                    chip.setTextColor(ui.light ? accent : 0xFFF8FAFC);
                } else {
                    chip.setBackground(ui.shape(
                            MessengerSettingsUi.withAlpha(accent, ui.light ? 0x0E : 0x16),
                            MessengerSettingsUi.withAlpha(accent, ui.light ? 0x4D : 0x59),
                            999));
                    chip.setTextColor(ui.light ? ui.text : 0xFFE2E8F0);
                }
                chip.setOnClickListener(v -> {
                    categoryHolder[0] = c[0];
                    renderRef[0].run();
                });
                chipFlow.addView(chip);
            }

            // Per-thread / sender filter chips
            threadChipRow.removeAllViews();
            List<MessengerRecalledVaultStore.ThreadFilterItem> threads = MessengerRecalledVaultStore.listThreadFilters();
            if (threads.size() > 1 || !threadFilterHolder[0].isEmpty()) {
                threadScroll.setVisibility(View.VISIBLE);
                Button allThreadsChip = ui.pillChip(
                        MessengerI18n.t("Mọi đoạn chat", "All threads"),
                        threadFilterHolder[0].isEmpty());
                allThreadsChip.setOnClickListener(v -> {
                    threadFilterHolder[0] = "";
                    renderRef[0].run();
                });
                LinearLayout.LayoutParams firstLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                firstLp.rightMargin = ui.dp(6);
                threadChipRow.addView(allThreadsChip, firstLp);
                for (final MessengerRecalledVaultStore.ThreadFilterItem tf : threads) {
                    boolean active = tf.key.equals(threadFilterHolder[0]);
                    Button tChip = ui.pillChip(tf.label + " (" + tf.count + ")", active);
                    tChip.setOnClickListener(v -> {
                        threadFilterHolder[0] = active ? "" : tf.key;
                        renderRef[0].run();
                    });
                    LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    tLp.rightMargin = ui.dp(6);
                    threadChipRow.addView(tChip, tLp);
                }
            } else {
                threadScroll.setVisibility(View.GONE);
            }

            // Entries
            listContainer.removeAllViews();
            List<MessengerRecalledVaultStore.VaultEntry> entries =
                    MessengerRecalledVaultStore.listEntries(queryHolder[0], categoryHolder[0], threadFilterHolder[0]);
            if (entries.isEmpty()) {
                LinearLayout emptyCard = ui.card();
                emptyCard.setPadding(ui.dp(18), ui.dp(24), ui.dp(18), ui.dp(24));
                emptyCard.setGravity(Gravity.CENTER_HORIZONTAL);
                TextView emptyTitle = ui.text(
                        queryHolder[0].isEmpty()
                                ? MessengerI18n.t("Chưa có tin nhắn thu hồi nào trong Kho", "No recalled messages captured yet")
                                : MessengerI18n.t("Không tìm thấy tin nhắn phù hợp", "No matching recalled messages"),
                        15f, ui.text, true);
                emptyTitle.setGravity(Gravity.CENTER);
                TextView emptySub = ui.text(
                        MessengerI18n.t(
                                "Khi ai đó thu hồi tin nhắn văn bản, ảnh, video, ghi âm hoặc nhãn dán, nội dung sẽ giữ lại ngay trong chat và xuất hiện tại đây.",
                                "Whenever someone unsends a text, photo, video, voice note, or sticker, it stays visible in-chat and appears here."),
                        12.5f, ui.muted, false);
                emptySub.setGravity(Gravity.CENTER);
                ui.add(emptyCard, emptyTitle, 0);
                ui.add(emptyCard, emptySub, 6);
                ui.add(listContainer, emptyCard, 4);
                return;
            }

            SimpleDateFormat fmt = new SimpleDateFormat("HH:mm:ss · dd/MM/yyyy", Locale.getDefault());
            for (final MessengerRecalledVaultStore.VaultEntry entry : entries) {
                LinearLayout card = buildEntryCard(activity, ui, entry, fmt, activePlayer, playingKey, stopPlayer, renderRef[0]);
                ui.add(listContainer, card, 10);
            }
        };

        searchBox.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                queryHolder[0] = s != null ? s.toString() : "";
                renderRef[0].run();
            }
        });

        exportTxtBtn.setOnClickListener(v -> {
            String saved = MessengerRecalledVaultStore.exportVaultToDownloads(activity, false);
            Toast.makeText(activity, saved != null
                    ? MessengerI18n.t("Đã xuất TXT: " + saved, "Exported TXT: " + saved)
                    : MessengerI18n.t("Kho đang trống hoặc không thể xuất TXT.", "Vault is empty or TXT export failed."),
                    Toast.LENGTH_LONG).show();
        });

        exportJsonBtn.setOnClickListener(v -> {
            String saved = MessengerRecalledVaultStore.exportVaultToDownloads(activity, true);
            Toast.makeText(activity, saved != null
                    ? MessengerI18n.t("Đã xuất JSON: " + saved, "Exported JSON: " + saved)
                    : MessengerI18n.t("Kho đang trống hoặc không thể xuất JSON.", "Vault is empty or JSON export failed."),
                    Toast.LENGTH_LONG).show();
        });

        clearAllBtn.setOnClickListener(v -> {
            if (MessengerRecalledVaultStore.getCount() == 0) {
                Toast.makeText(activity, MessengerI18n.t("Kho đang trống.", "Vault is already empty."), Toast.LENGTH_SHORT).show();
                return;
            }
            MessengerSettingsDialog.showAuroraConfirmSheet(
                    activity,
                    MessengerI18n.t("🗑️ Xóa toàn bộ Kho tin nhắn thu hồi?", "🗑️ Clear entire Recalled Vault?"),
                    MessengerI18n.t(
                            "Thao tác này sẽ xóa toàn bộ lịch sử tin nhắn và media thu hồi đã lưu trên máy.",
                            "This permanently removes all saved recalled messages and archived media on this device."),
                    true, true,
                    MessengerI18n.t("Xóa sạch", "Clear all"),
                    () -> {
                        stopPlayer.run();
                        MessengerRecalledVaultStore.clearAll();
                        renderRef[0].run();
                    },
                    MessengerI18n.t("Hủy", "Cancel"),
                    null);
        });

        renderRef[0].run();

        dialog.setContentView(root);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setBackgroundDrawable(new ColorDrawable(ui.background));
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            MessengerSettingsDialog.applySystemBars(w, ui);
        }
        dialog.show();
    }

    private static LinearLayout buildEntryCard(
            final Activity activity,
            final MessengerSettingsUi ui,
            final MessengerRecalledVaultStore.VaultEntry entry,
            final SimpleDateFormat fmt,
            final MediaPlayer[] activePlayer,
            final String[] playingKey,
            final Runnable stopPlayer,
            final Runnable onRefresh) {

        LinearLayout card = ui.card();
        card.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12));

        // Top meta row: sender + type badge + timestamp
        LinearLayout metaRow = ui.row();
        metaRow.setGravity(Gravity.CENTER_VERTICAL);
        String who = entry.isSelf
                ? MessengerI18n.t("Bạn (Tự thu hồi)", "You (Self-recalled)")
                : (entry.senderName.isEmpty() ? MessengerI18n.t("Người gửi", "Sender") : entry.senderName);
        TextView whoTv = ui.text(who, 14.5f, ui.text, true);
        metaRow.addView(whoTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        boolean isEditedOnly = MessengerRecalledVaultStore.TYPE_EDITED.equals(entry.contentType);
        boolean isViewOnce = entry.isViewOnce();
        int pillColor = isViewOnce ? CYAN_BADGE : (isEditedOnly ? AMBER_BADGE : CRIMSON_BADGE);
        String pillLabel = isViewOnce
                ? MessengerI18n.t("● Xem 1 lần", "● View-Once")
                : ("● " + localizedTypeLabel(entry.contentType));
        TextView typePill = ui.text(pillLabel, 11f, pillColor, true);
        typePill.setPadding(ui.dp(9), ui.dp(3), ui.dp(9), ui.dp(3));
        typePill.setBackground(ui.shape(
                MessengerSettingsUi.withAlpha(pillColor, ui.light ? 0x1C : 0x2A),
                MessengerSettingsUi.withAlpha(pillColor, 0xCC),
                999));
        metaRow.addView(typePill);
        ui.add(card, metaRow, 0);

        if (entry.sentTimestampMs > 0L) {
            String sentFormatted = MessengerTimestampHelper.formatVaultFullDateTime(
                    entry.sentTimestampMs, entry.threadId);
            ui.add(card, ui.text(
                    MessengerI18n.t("Gửi lúc ", "Sent at ")
                            + (sentFormatted.isEmpty() ? fmt.format(new Date(entry.sentTimestampMs)) : sentFormatted),
                    11.5f, ui.muted, false), 3);
        }
        if (entry.recalledTimestampMs > 0L) {
            String recFormatted = MessengerTimestampHelper.formatVaultFullDateTime(
                    entry.recalledTimestampMs, entry.threadId);
            ui.add(card, ui.text(
                    (isEditedOnly
                            ? MessengerI18n.t("Đã sửa lúc ", "Edited at ")
                            : MessengerI18n.t("Đã thu hồi lúc ", "Recalled at "))
                            + (recFormatted.isEmpty() ? fmt.format(new Date(entry.recalledTimestampMs)) : recFormatted),
                    11.5f, isEditedOnly ? AMBER_BADGE : CRIMSON_BADGE, false), 2);
        }

        // Body text / caption (plus full chronological edit history if present)
        String bodyText = entry.displayPreview();
        if (entry.editHistory.size() >= 2) {
            LinearLayout histBox = ui.column();
            histBox.setPadding(ui.dp(10), ui.dp(8), ui.dp(10), ui.dp(8));
            histBox.setBackground(ui.shape(MessengerSettingsUi.withAlpha(AMBER_BADGE, ui.light ? 0x10 : 0x1A),
                    MessengerSettingsUi.withAlpha(AMBER_BADGE, 0x44), 10));
            for (int i = 0; i < entry.editHistory.size(); i++) {
                String tag = i == 0
                        ? MessengerI18n.t("Gốc: ", "Original: ")
                        : (i == entry.editHistory.size() - 1
                        ? MessengerI18n.t("Hiện tại: ", "Latest: ")
                        : MessengerI18n.t("Sửa #" + i + ": ", "Edit #" + i + ": "));
                TextView rowTv = ui.text(tag + entry.editHistory.get(i), 13f,
                        i == 0 ? AMBER_BADGE : ui.text, i == 0);
                ui.add(histBox, rowTv, i == 0 ? 0 : 4);
            }
            ui.add(card, histBox, 6);
        } else {
            TextView bodyTv = ui.text(bodyText, 14f, ui.text, false);
            bodyTv.setPadding(0, ui.dp(6), 0, ui.dp(4));
            ui.add(card, bodyTv, 2);
        }

        // Archived media preview or audio playback
        final File archivedFile = !entry.archivedPath.isEmpty() ? new File(entry.archivedPath) : null;
        final boolean hasFile = archivedFile != null && archivedFile.isFile() && archivedFile.length() > 0L;

        if (hasFile && (MessengerRecalledVaultStore.TYPE_PHOTO.equals(entry.contentType)
                || MessengerRecalledVaultStore.TYPE_STICKER.equals(entry.contentType))) {
            Bitmap thumb = decodeSampledBitmap(archivedFile, ui.dp(240), ui.dp(180));
            if (thumb != null) {
                ImageView iv = new ImageView(activity);
                iv.setImageBitmap(thumb);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setAdjustViewBounds(true);
                iv.setMaxHeight(ui.dp(180));
                iv.setOnClickListener(v -> showImageZoomDialog(activity, ui, archivedFile, entry));
                LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                ivLp.topMargin = ui.dp(6);
                card.addView(iv, ivLp);
            }
        }

        if (hasFile && MessengerRecalledVaultStore.TYPE_VIDEO.equals(entry.contentType)) {
            File thumbFile = MessengerRecalledMessageKeeper.ensureVideoThumbnailFile(archivedFile);
            Bitmap vThumb = thumbFile != null ? decodeSampledBitmap(thumbFile, ui.dp(260), ui.dp(190)) : null;
            if (vThumb != null) {
                FrameLayout previewBox = new FrameLayout(activity);
                ImageView iv = new ImageView(activity);
                iv.setImageBitmap(vThumb);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setAdjustViewBounds(true);
                iv.setMaxHeight(ui.dp(190));
                previewBox.addView(iv, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                TextView playOverlay = ui.text("▶", 24f, 0xFFFFFFFF, true);
                playOverlay.setGravity(Gravity.CENTER);
                playOverlay.setBackground(ui.shape(0xAA000000, 0x66FFFFFF, 28));
                FrameLayout.LayoutParams pLp = new FrameLayout.LayoutParams(ui.dp(56), ui.dp(56), Gravity.CENTER);
                previewBox.addView(playOverlay, pLp);

                previewBox.setOnClickListener(v -> {
                    stopPlayer.run();
                    showVideoPlayerDialog(activity, ui, archivedFile, entry);
                });
                LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                boxLp.topMargin = ui.dp(6);
                card.addView(previewBox, boxLp);
            }
            String dur = MessengerRecalledVaultStore.formatDuration(entry.durationMs);
            String watchLabel = dur.isEmpty()
                    ? MessengerI18n.t("▶ Xem video đã thu hồi", "▶ Watch recalled video")
                    : MessengerI18n.t("▶ Xem video (" + dur + ")", "▶ Watch video (" + dur + ")");
            Button watchBtn = ui.tonalButton(watchLabel);
            watchBtn.setOnClickListener(v -> {
                stopPlayer.run();
                showVideoPlayerDialog(activity, ui, archivedFile, entry);
            });
            ui.add(card, watchBtn, 6);
        }

        if (hasFile && MessengerRecalledVaultStore.TYPE_AUDIO.equals(entry.contentType)) {
            final String pk = entry.primaryKey();
            final boolean isPlayingThis = pk.equals(playingKey[0]);
            String dur = MessengerRecalledVaultStore.formatDuration(entry.durationMs);
            String label = isPlayingThis
                    ? MessengerI18n.t("⏹ Dừng phát thoại", "⏹ Stop voice playback")
                    : MessengerI18n.t("▶ Nghe tin nhắn thoại" + (dur.isEmpty() ? "" : " (" + dur + ")"),
                            "▶ Play voice message" + (dur.isEmpty() ? "" : " (" + dur + ")"));
            Button playBtn = ui.tonalButton(label);
            playBtn.setOnClickListener(v -> {
                if (pk.equals(playingKey[0])) {
                    stopPlayer.run();
                    onRefresh.run();
                    return;
                }
                stopPlayer.run();
                try {
                    MediaPlayer mp = new MediaPlayer();
                    mp.setDataSource(archivedFile.getAbsolutePath());
                    mp.setOnCompletionListener(m -> {
                        stopPlayer.run();
                        onRefresh.run();
                    });
                    mp.prepare();
                    mp.start();
                    activePlayer[0] = mp;
                    playingKey[0] = pk;
                    onRefresh.run();
                } catch (Throwable t) {
                    stopPlayer.run();
                    Toast.makeText(activity, MessengerI18n.t(
                            "Không thể phát tệp âm thanh này.", "Could not play archived audio."), Toast.LENGTH_SHORT).show();
                }
            });
            ui.add(card, playBtn, 6);
        }

        // Action pills row: Copy / Save Media / Delete
        MessengerSettingsUi.WrapFlowLayout actions =
                new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));

        Button copyBtn = ui.pillChip(MessengerI18n.t("Sao chép", "Copy"), false);
        copyBtn.setOnClickListener(v -> {
            copySensitive(activity, bodyText);
            Toast.makeText(activity, MessengerI18n.t("Đã sao chép nội dung!", "Copied text!"), Toast.LENGTH_SHORT).show();
        });
        actions.addView(copyBtn);

        if (hasFile) {
            Button saveBtn = ui.pillChip(MessengerI18n.t("⬇ Lưu 1 chạm", "⬇ 1-Tap Save"), true);
            saveBtn.setBackground(ui.shape(
                    MessengerSettingsUi.withAlpha(CYAN_BADGE, ui.light ? 0x22 : 0x34),
                    MessengerSettingsUi.withAlpha(CYAN_BADGE, 0xD9),
                    999));
            saveBtn.setTextColor(ui.light ? CYAN_BADGE : 0xFFE0F2FE);
            saveBtn.setOnClickListener(v -> {
                String saved = MessengerRecalledVaultStore.saveArchivedMediaToDownloads(activity, entry);
                Toast.makeText(activity, saved != null
                        ? MessengerI18n.t("Đã lưu vào thư viện: " + saved, "Saved to Downloads: " + saved)
                        : MessengerI18n.t("Không thể lưu tệp media.", "Failed to save media."), Toast.LENGTH_LONG).show();
            });
            actions.addView(saveBtn);
        }

        if (MessengerRecalledVaultStore.TYPE_FILE.equals(entry.contentType) && hasFile) {
            Button openFileBtn = ui.pillChip(MessengerI18n.t("Mở tệp", "Open file"), false);
            openFileBtn.setOnClickListener(v -> {
                String saved = MessengerRecalledVaultStore.saveArchivedMediaToDownloads(activity, entry);
                Toast.makeText(activity, saved != null
                        ? MessengerI18n.t("Đã lưu tệp ra " + saved, "Saved attachment to " + saved)
                        : MessengerI18n.t("Không thể xuất tệp đính kèm.", "Failed to export attachment."), Toast.LENGTH_LONG).show();
            });
            actions.addView(openFileBtn);
        }

        Button delBtn = ui.pillChip(MessengerI18n.t("Xóa", "Delete"), false);
        delBtn.setOnClickListener(v -> {
            if (entry.primaryKey().equals(playingKey[0])) stopPlayer.run();
            MessengerRecalledVaultStore.deleteEntry(entry.primaryKey());
            onRefresh.run();
        });
        actions.addView(delBtn);

        ui.add(card, actions, 8);
        return card;
    }

    private static void showVideoPlayerDialog(
            final Activity activity,
            final MessengerSettingsUi ui,
            final File videoFile,
            final MessengerRecalledVaultStore.VaultEntry entry) {
        if (activity == null || videoFile == null || !videoFile.isFile()) return;
        try {
            final Dialog d = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            FrameLayout box = new FrameLayout(activity);
            box.setBackgroundColor(0xFF000000);

            final VideoView vv = new VideoView(activity);
            FrameLayout.LayoutParams vLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER);
            box.addView(vv, vLp);

            MediaController mc = new MediaController(activity);
            mc.setAnchorView(vv);
            vv.setMediaController(mc);
            vv.setVideoPath(videoFile.getAbsolutePath());
            vv.setOnPreparedListener(mp -> {
                try {
                    mp.setLooping(true);
                    vv.start();
                } catch (Throwable ignored) {}
            });
            vv.setOnErrorListener((mp, what, extra) -> {
                Toast.makeText(activity, MessengerI18n.t(
                        "Không thể phát video này.", "Could not play archived video."), Toast.LENGTH_SHORT).show();
                return true;
            });

            if (entry != null) {
                Button savePill = ui.pillChip(MessengerI18n.t("⬇ Lưu HD", "⬇ Save HD"), true);
                savePill.setBackground(ui.shape(0x550284C7, 0xE638BDF8, 999));
                savePill.setTextColor(0xFFF0F9FF);
                savePill.setOnClickListener(v -> {
                    String saved = MessengerRecalledVaultStore.saveArchivedMediaToDownloads(activity, entry);
                    Toast.makeText(activity, saved != null
                            ? MessengerI18n.t("Đã lưu video: " + saved, "Saved video: " + saved)
                            : MessengerI18n.t("Không thể lưu video.", "Failed to save video."), Toast.LENGTH_LONG).show();
                });
                FrameLayout.LayoutParams sLp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
                sLp.topMargin = ui.dp(20);
                sLp.leftMargin = ui.dp(16);
                box.addView(savePill, sLp);
            }

            FrameLayout closeBtn = ui.circleIconButton(
                    MessengerVectorIcons.CLOSE, 0xFFFFFFFF,
                    MessengerI18n.t("Đóng", "Close"),
                    v -> {
                        try { vv.stopPlayback(); } catch (Throwable ignored) {}
                        try { d.dismiss(); } catch (Throwable ignored) {}
                    });
            FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(ui.dp(40), ui.dp(40), Gravity.TOP | Gravity.END);
            cLp.topMargin = ui.dp(20);
            cLp.rightMargin = ui.dp(16);
            box.addView(closeBtn, cLp);

            d.setOnDismissListener(dialog -> {
                try { vv.stopPlayback(); } catch (Throwable ignored) {}
            });
            d.setContentView(box);
            d.show();
        } catch (Throwable t) {
            Toast.makeText(activity, MessengerI18n.t(
                    "Không thể mở trình phát video.", "Could not open video player."), Toast.LENGTH_SHORT).show();
        }
    }

    private static void showImageZoomDialog(
            final Activity activity,
            final MessengerSettingsUi ui,
            final File imgFile,
            final MessengerRecalledVaultStore.VaultEntry entry) {
        try {
            Bitmap full = decodeSampledBitmap(imgFile, 1440, 1440);
            if (full == null) return;
            Dialog d = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            FrameLayout box = new FrameLayout(activity);
            box.setBackgroundColor(0xF0000000);
            ImageView iv = new ImageView(activity);
            iv.setImageBitmap(full);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setOnClickListener(v -> d.dismiss());
            box.addView(iv, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            if (entry != null) {
                Button savePill = ui.pillChip(MessengerI18n.t("⬇ Lưu ảnh HD", "⬇ Save HD"), true);
                savePill.setBackground(ui.shape(0x550284C7, 0xE638BDF8, 999));
                savePill.setTextColor(0xFFF0F9FF);
                savePill.setOnClickListener(v -> {
                    String saved = MessengerRecalledVaultStore.saveArchivedMediaToDownloads(activity, entry);
                    Toast.makeText(activity, saved != null
                            ? MessengerI18n.t("Đã lưu ảnh: " + saved, "Saved photo: " + saved)
                            : MessengerI18n.t("Không thể lưu ảnh.", "Failed to save photo."), Toast.LENGTH_LONG).show();
                });
                FrameLayout.LayoutParams sLp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
                sLp.bottomMargin = ui.dp(28);
                box.addView(savePill, sLp);
            }

            d.setContentView(box);
            d.show();
        } catch (Throwable ignored) {}
    }

    private static Bitmap decodeSampledBitmap(File file, int reqW, int reqH) {
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
            int w = opts.outWidth;
            int h = opts.outHeight;
            if (w <= 0 || h <= 0) return null;
            int sample = 1;
            while ((w / sample) > reqW * 2 || (h / sample) > reqH * 2) {
                sample *= 2;
            }
            BitmapFactory.Options dec = new BitmapFactory.Options();
            dec.inSampleSize = sample;
            return BitmapFactory.decodeFile(file.getAbsolutePath(), dec);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void copySensitive(Context ctx, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            ClipData clip = ClipData.newPlainText("Messenger Aurora", text);
            if (Build.VERSION.SDK_INT >= 33) {
                PersistableBundle extras = new PersistableBundle();
                extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true);
                clip.getDescription().setExtras(extras);
            }
            cm.setPrimaryClip(clip);
        } catch (Throwable ignored) {}
    }

    private static String localizedTypeLabel(String type) {
        if (MessengerRecalledVaultStore.TYPE_EDITED.equals(type)) return MessengerI18n.t("Đã sửa", "Edited");
        if (MessengerRecalledVaultStore.TYPE_TEXT.equals(type)) return MessengerI18n.t("Văn bản", "Text");
        if (MessengerRecalledVaultStore.TYPE_PHOTO.equals(type)) return MessengerI18n.t("Hình ảnh", "Photo");
        if (MessengerRecalledVaultStore.TYPE_VIDEO.equals(type)) return MessengerI18n.t("Video", "Video");
        if (MessengerRecalledVaultStore.TYPE_AUDIO.equals(type)) return MessengerI18n.t("Ghi âm", "Voice");
        if (MessengerRecalledVaultStore.TYPE_STICKER.equals(type)) return MessengerI18n.t("Nhãn dán", "Sticker");
        if (MessengerRecalledVaultStore.TYPE_FILE.equals(type)) return MessengerI18n.t("Tệp", "File");
        if (MessengerRecalledVaultStore.TYPE_LINK.equals(type)) return MessengerI18n.t("Liên kết", "Link");
        return MessengerI18n.t("Tin nhắn", "Message");
    }

    private static String formatBytes(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }
}
