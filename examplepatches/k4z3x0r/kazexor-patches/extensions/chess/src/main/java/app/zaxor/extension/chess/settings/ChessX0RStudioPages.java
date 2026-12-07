package app.zaxor.extension.chess.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;
import app.zaxor.extension.chess.board.Speech;
import app.zaxor.extension.chess.discord.DiscordAuth;
import app.zaxor.extension.chess.discord.DiscordPresence;
import app.zaxor.extension.chess.discord.DiscordSettings;
import app.zaxor.extension.chess.gamereview.GameReview;
import app.zaxor.extension.chess.lichesspuzzle.LichessPuzzles;
import app.zaxor.extension.chess.logs.LogsActivity;
import app.zaxor.extension.chess.stockfish.BridgeBenchmark;
import app.zaxor.extension.chess.stockfish.BridgeDiscovery;
import app.zaxor.extension.chess.stockfish.BridgeSettings;
import app.zaxor.extension.chess.x0r.AudioHapticsControl;
import app.zaxor.extension.chess.x0r.BackupManager;
import app.zaxor.extension.chess.x0r.BiometricAppLock;
import app.zaxor.extension.chess.x0r.CacheManager;
import app.zaxor.extension.chess.x0r.CuratedPalettes;
import app.zaxor.extension.chess.x0r.DisplayControls;
import app.zaxor.extension.chess.x0r.HighRefreshRate;
import app.zaxor.extension.chess.x0r.LocalCustomTitle;
import app.zaxor.extension.chess.x0r.NightDimmer;
import app.zaxor.extension.chess.x0r.SessionStats;
import app.zaxor.extension.chess.x0r.TelemetryBlocker;
import app.zaxor.extension.chess.x0r.TypographyAccessibility;
import app.zaxor.extension.chess.x0r.ZenMode;

/**
 * Modular sub-page renderers for all Chess X0R Studio configuration pages.
 */
final class ChessX0RStudioPages {
    private static final int TEXT = 0xFFFFFFFF;
    private static final int SUB = 0xFFB4B2B0;

    interface Host {
        Activity activity();
        LinearLayout list();
        int cardColor();
        int lineColor();
        int accent();
        void refresh();
        void restartNeeded();
    }

    private ChessX0RStudioPages() {}

    static String titleFor(String page) {
        if (Features.PAGE_PALETTE.equals(page)) return ChessI18n.t("Bảng màu tối & AMOLED", "AMOLED & Dark Palettes");
        if (Features.PAGE_COMPUTER_REVIEW.equals(page)) return ChessI18n.t("Stockfish trên Máy tính (LAN)", "Stockfish on PC (LAN)");
        if (Features.PAGE_DISCORD.equals(page)) return "Discord Rich Presence";
        if (Features.PAGE_ZEN.equals(page)) return ChessI18n.t("Chế độ Thiền (Zen Mode)", "Zen / Focus Mode");
        if (Features.PAGE_DIMMER.equals(page)) return ChessI18n.t("Lọc đêm & Giảm sáng sâu", "Night Dimmer & Filter");
        if (Features.PAGE_AUDIO.equals(page)) return ChessI18n.t("Âm lượng & Đọc nước đi", "Audio & Move Speech");
        if (Features.PAGE_DISPLAY.equals(page)) return ChessI18n.t("Màn hình, 120Hz & Cỡ chữ", "Display, 120Hz & Font");
        if (Features.PAGE_SECURITY.equals(page)) return ChessI18n.t("Bảo mật & Khóa ứng dụng", "Security & App Lock");
        if (Features.PAGE_STATS.equals(page)) return ChessI18n.t("Thống kê phiên & Tilt Guard", "Session Stats & Tilt Guard");
        if (Features.PAGE_TITLE.equals(page)) return ChessI18n.t("Danh hiệu cục bộ (Local)", "Local Cosmetic Title");
        if (Features.PAGE_CACHE.equals(page)) return ChessI18n.t("Bộ nhớ đệm & Lưu trữ", "Storage & Cache Manager");
        if (Features.PAGE_BACKUP.equals(page)) return ChessI18n.t("Sao lưu & Chẩn đoán", "Backup & Diagnostics");
        return null;
    }

    static boolean render(String page, Host h) {
        if (Features.PAGE_PALETTE.equals(page)) { renderPalettes(h); return true; }
        if (Features.PAGE_COMPUTER_REVIEW.equals(page)) { renderComputerReview(h); return true; }
        if (Features.PAGE_DISCORD.equals(page)) { renderDiscord(h); return true; }
        if (Features.PAGE_ZEN.equals(page)) { renderZen(h); return true; }
        if (Features.PAGE_DIMMER.equals(page)) { renderDimmer(h); return true; }
        if (Features.PAGE_AUDIO.equals(page)) { renderAudio(h); return true; }
        if (Features.PAGE_DISPLAY.equals(page)) { renderDisplay(h); return true; }
        if (Features.PAGE_SECURITY.equals(page)) { renderSecurity(h); return true; }
        if (Features.PAGE_STATS.equals(page)) { renderStats(h); return true; }
        if (Features.PAGE_TITLE.equals(page)) { renderLocalTitle(h); return true; }
        if (Features.PAGE_CACHE.equals(page)) { renderCache(h); return true; }
        if (Features.PAGE_BACKUP.equals(page)) { renderBackup(h); return true; }
        return false;
    }

    private static void renderPalettes(Host h) {
        addSection(h, ChessI18n.t("Chọn bảng màu tối (6 chủ đề)", "Choose Dark Palette (6 Themes)"));
        LinearLayout card = addCard(h);
        String current = CuratedPalettes.selectedId();
        for (int i = 0; i < CuratedPalettes.PALETTES.length; i++) {
            CuratedPalettes.Palette pal = CuratedPalettes.PALETTES[i];
            if (i > 0) addDivider(h, card);
            boolean chosen = pal.id.equals(current);
            LinearLayout row = makeRow(h.activity());
            View swatch = new View(h.activity());
            GradientDrawable swBg = new GradientDrawable();
            swBg.setColor(pal.card);
            swBg.setStroke(Utils.dp(2), pal.accentHint);
            swBg.setCornerRadius(Utils.dp(8));
            swatch.setBackground(swBg);
            LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(Utils.dp(30), Utils.dp(30));
            swLp.setMarginEnd(Utils.dp(12));
            row.addView(swatch, swLp);

            TextView tv = makeLabel(h.activity(), pal.name() + (chosen ? "  ✓" : ""), chosen ? h.accent() : TEXT, 15f, chosen);
            row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.setOnClickListener(v -> {
                CuratedPalettes.setSelectedId(pal.id);
                h.restartNeeded();
            });
            card.addView(row);
        }
        addCaption(h, ChessI18n.t("Khởi động lại ứng dụng để áp dụng toàn bộ bảng màu tối mới.",
            "Restart Chess.com to apply the selected palette everywhere."));
    }

    private static void renderComputerReview(Host h) {
        addSection(h, ChessI18n.t("Kết nối sf-bridge qua Wi-Fi", "LAN sf-bridge Connection"));
        LinearLayout card = addCard(h);
        addInfoRow(h, card, ChessI18n.t("Địa chỉ hiện tại", "Current Host"),
            BridgeSettings.configured() ? BridgeSettings.address() : ChessI18n.t("Chưa thiết lập", "Not configured"));
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Nhập IP & Cổng máy tính", "Set Computer Host & Port"), v -> promptBridgeHost(h));
        if (Features.networkScanPatched()) {
            addDivider(h, card);
            addButtonRow(h, card, ChessI18n.t("Tự động quét mạng Wi-Fi tìm sf-bridge", "Scan Wi-Fi Network for sf-bridge"), v -> {
                Utils.toast(ChessI18n.t("Đang quét mạng LAN...", "Scanning local Wi-Fi..."));
                new Thread(() -> {
                    BridgeDiscovery.Result res = BridgeDiscovery.find(BridgeSettings.port());
                    h.activity().runOnUiThread(() -> {
                        if (h.activity().isFinishing() || h.activity().isDestroyed()) return;
                        if (res != null && res.devices != null && !res.devices.isEmpty()) {
                            BridgeDiscovery.Device dev = res.devices.get(0);
                            BridgeSettings.setHost(dev.host);
                            BridgeSettings.setPort(dev.port);
                            BridgeSettings.remember(dev.host, dev.port);
                            Utils.toast(ChessI18n.t("Đã tìm thấy: " + dev.label(), "Found: " + dev.label()));
                            h.refresh();
                        } else {
                            Utils.toast(ChessI18n.t("Không tìm thấy sf-bridge trong mạng", "No sf-bridge found on Wi-Fi"));
                        }
                    });
                }, "X0RBridgeScan").start();
            });
            addDivider(h, card);
            addSwitchRow(h, card, ChessI18n.t("Tự quét Wi-Fi khi máy tính đổi IP", "Auto-Scan Wi-Fi on Unreachable Host"),
                BridgeSettings.autoScan(), BridgeSettings::setAutoScan);
        }
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Đo tốc độ kết nối (Benchmark)", "Run Connection Benchmark"), v -> {
            Utils.toast(ChessI18n.t("Đang kiểm tra tốc độ...", "Running benchmark..."));
            new Thread(() -> {
                String msg;
                try {
                    BridgeBenchmark.Report rep = BridgeBenchmark.run();
                    msg = rep == null ? "Benchmark failed" : rep.toString();
                } catch (Throwable t) {
                    msg = t.getMessage() == null ? "Benchmark failed" : t.getMessage();
                }
                final String finalMsg = msg;
                h.activity().runOnUiThread(() -> Utils.toast(finalMsg));
            }, "X0RBridgeBench").start();
        });

        addSection(h, ChessI18n.t("Hiệu năng Stockfish trên Máy tính", "Computer Stockfish Tuning"));
        LinearLayout tuneCard = addCard(h);
        int pcDepth = GameReview.computerDepthIndex();
        addButtonRow(h, tuneCard,
            ChessI18n.t("Độ sâu phân tích PC: ", "PC Review Depth: ") + GameReview.REVIEW_DEPTH_NAMES[pcDepth],
            v -> {
                GameReview.setComputerDepthIndex((pcDepth + 1) % GameReview.REVIEW_DEPTH_NAMES.length);
                h.refresh();
            });
        addDivider(h, tuneCard);
        int curThreads = BridgeSettings.threads();
        int[] threadPresets = {0, 2, 4, 8, 16, 32};
        addButtonRow(h, tuneCard,
            ChessI18n.t("Số luồng CPU (Threads): ", "CPU Threads: ") + (curThreads == 0 ? "Auto" : String.valueOf(curThreads)),
            v -> {
                int idx = 0;
                for (int i = 0; i < threadPresets.length; i++) if (threadPresets[i] == curThreads) idx = i;
                BridgeSettings.setThreads(threadPresets[(idx + 1) % threadPresets.length]);
                h.refresh();
            });
        addDivider(h, tuneCard);
        int curHash = BridgeSettings.hashMb();
        int[] hashPresets = {0, 64, 256, 512, 1024, 2048};
        addButtonRow(h, tuneCard,
            ChessI18n.t("Bộ nhớ Hash: ", "Hash Memory: ") + (curHash == 0 ? "Auto" : (curHash + " MB")),
            v -> {
                int idx = 0;
                for (int i = 0; i < hashPresets.length; i++) if (hashPresets[i] == curHash) idx = i;
                BridgeSettings.setHashMb(hashPresets[(idx + 1) % hashPresets.length]);
                h.refresh();
            });

        List<String> savedHosts = BridgeSettings.saved();
        if (!savedHosts.isEmpty()) {
            addSection(h, ChessI18n.t("Máy tính đã lưu trong mạng LAN", "Saved LAN Computers"));
            LinearLayout savedCard = addCard(h);
            for (int i = 0; i < savedHosts.size(); i++) {
                String addr = savedHosts.get(i);
                if (i > 0) addDivider(h, savedCard);
                boolean active = addr.equals(BridgeSettings.address());
                addButtonRow(h, savedCard, addr + (active ? "  ✓" : ""), v -> {
                    BridgeSettings.use(addr);
                    h.refresh();
                });
            }
            addDivider(h, savedCard);
            addButtonRow(h, savedCard, ChessI18n.t("Xóa danh sách máy đã lưu", "Forget Saved Computers"), v -> {
                BridgeSettings.forgetAll();
                h.refresh();
            });
        }
    }

    private static void promptBridgeHost(Host h) {
        Activity act = h.activity();
        LinearLayout box = new LinearLayout(act);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(Utils.dp(20), Utils.dp(12), Utils.dp(20), Utils.dp(8));
        EditText hostIn = new EditText(act);
        hostIn.setHint("192.168.1.10");
        hostIn.setText(BridgeSettings.host());
        EditText portIn = new EditText(act);
        portIn.setInputType(InputType.TYPE_CLASS_NUMBER);
        portIn.setText(String.valueOf(BridgeSettings.port()));
        EditText tokenIn = new EditText(act);
        tokenIn.setHint("Token (optional)");
        tokenIn.setText(BridgeSettings.token());
        box.addView(hostIn);
        box.addView(portIn);
        box.addView(tokenIn);
        new AlertDialog.Builder(act)
            .setTitle("sf-bridge")
            .setView(box)
            .setPositiveButton(ChessI18n.t("Lưu", "Save"), (d, w) -> {
                BridgeSettings.setHost(hostIn.getText().toString().trim());
                try {
                    BridgeSettings.setPort(Integer.parseInt(portIn.getText().toString().trim()));
                } catch (Throwable ignored) {}
                BridgeSettings.setToken(tokenIn.getText().toString().trim());
                h.refresh();
            })
            .setNegativeButton(ChessI18n.t("Hủy", "Cancel"), null)
            .show();
    }

    private static void renderDiscord(Host h) {
        addSection(h, "Discord Rich Presence");
        LinearLayout card = addCard(h);
        addInfoRow(h, card, ChessI18n.t("Trạng thái", "Status"), DiscordPresence.state());
        addDivider(h, card);
        addInfoRow(h, card, ChessI18n.t("Tài khoản", "Account"),
            DiscordAuth.linked() ? DiscordPresence.userName() : ChessI18n.t("Chưa liên kết", "Not connected"));
        addDivider(h, card);
        addButtonRow(h, card,
            DiscordAuth.linked()
                ? ChessI18n.t("Ngắt kết nối Discord", "Disconnect Discord")
                : ChessI18n.t("Kết nối tài khoản Discord (OAuth)", "Connect Discord Account (OAuth)"),
            v -> {
                if (DiscordAuth.linked()) {
                    DiscordAuth.signOut();
                    DiscordPresence.refresh();
                    h.refresh();
                } else if (!DiscordAuth.configured(h.activity())) {
                    Utils.toast(ChessI18n.t(
                        "Chưa cấu hình Discord Client ID khi vá APK",
                        "Discord Client ID was not configured when patching"
                    ));
                } else {
                    try {
                        String url = DiscordAuth.begin(h.activity());
                        h.activity().startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    } catch (Throwable t) {
                        Utils.logError("Discord login launch failed", t);
                    }
                }
            });
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Trạng thái hiển thị: ", "Online status: ") + DiscordSettings.status(), v -> {
            String[] statuses = {"online", "idle", "dnd"};
            int idx = 0;
            for (int i = 0; i < statuses.length; i++) if (statuses[i].equals(DiscordSettings.status())) idx = i;
            DiscordSettings.setStatus(statuses[(idx + 1) % statuses.length]);
            DiscordPresence.refresh();
            h.refresh();
        });
    }

    private static void renderZen(Host h) {
        addSection(h, ChessI18n.t("Tùy chọn tập trung trong ván đấu", "In-Game Focus Controls"));
        LinearLayout card = addCard(h);
        addSwitchRow(h, card, ChessI18n.t("Ẩn Elo & Thông số đối thủ", "Hide Opponent Ratings"), ZenMode.hideRatings(), ZenMode::setHideRatings);
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Ẩn bong bóng chat", "Hide Chat Bubbles"), ZenMode.hideChat(), ZenMode::setHideChat);
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Ẩn huy hiệu giải đấu / League", "Hide League & Trophy Badges"), ZenMode.hideLeague(), ZenMode::setHideLeague);
    }

    private static void renderDimmer(Host h) {
        addSection(h, ChessI18n.t("Độ mờ & Lọc ánh sáng xanh", "Dimmer Intensity & Blue-Light Filter"));
        LinearLayout card = addCard(h);
        addSliderRow(h, card, ChessI18n.t("Mức giảm sáng", "Dim Intensity"), 10, 75, NightDimmer.dimPercent(), "%", pct -> {
            NightDimmer.setDimPercent(pct);
            NightDimmer.apply(h.activity());
        });
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Tông hổ phách lọc ánh sáng xanh", "Warm Amber Blue-Light Filter"),
            NightDimmer.warmFilter(), v -> { NightDimmer.setWarmFilter(v); NightDimmer.apply(h.activity()); });
        addDivider(h, card);
        int sH = NightDimmer.startHour();
        int eH = NightDimmer.endHour();
        String schedLabel = String.format(Locale.US, "%02d:00–%02d:00", sH, eH);
        addSwitchRow(h, card, ChessI18n.t("Tự động bật ban đêm (" + schedLabel + ")", "Auto Night Schedule (" + schedLabel + ")"),
            NightDimmer.scheduled(), v -> { NightDimmer.setScheduled(v); NightDimmer.apply(h.activity()); });
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Giờ bắt đầu lọc đêm: ", "Schedule Start Hour: ") + String.format(Locale.US, "%02d:00", sH), v -> {
            NightDimmer.setStartHour((sH + 1) % 24);
            h.refresh();
        });
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Giờ tắt lọc đêm: ", "Schedule End Hour: ") + String.format(Locale.US, "%02d:00", eH), v -> {
            NightDimmer.setEndHour((eH + 1) % 24);
            h.refresh();
        });
    }

    private static void renderAudio(Host h) {
        addSection(h, ChessI18n.t("Âm thanh bàn cờ & Đọc nước đi TTS", "Board Audio & Voice Announcements"));
        LinearLayout card = addCard(h);
        addSliderRow(h, card, ChessI18n.t("Âm lượng quân cờ", "Move Sound Volume"), 0, 100, AudioHapticsControl.soundVolumePercent(), "%",
            AudioHapticsControl::setSoundVolumePercent);
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Đọc tọa độ khi chạm ô (a1–h8)", "Speak Tapped Square Coordinates"),
            Speech.rawSpeakCoordinates(), Speech::setSpeakCoordinates);
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Đọc nước đi vừa đánh (VI/EN)", "Speak Played Move Notation (VI/EN)"),
            Speech.rawSpeakNotation(), Speech::setSpeakNotation);
    }

    private static void renderDisplay(Host h) {
        addSection(h, ChessI18n.t("Hiển thị, 120Hz & Trợ năng", "Display, 120Hz & Accessibility"));
        LinearLayout card = addCard(h);
        int curHz = HighRefreshRate.targetHz();
        String hzLabel = curHz == 0 ? ChessI18n.t("Tối đa phần cứng", "Max Hardware Hz") : (curHz + " Hz");
        addButtonRow(h, card, ChessI18n.t("Tần số quét mục tiêu: ", "Target Refresh Rate: ") + hzLabel, v -> {
            int[] presets = HighRefreshRate.PRESETS;
            int idx = 0;
            for (int i = 0; i < presets.length; i++) if (presets[i] == curHz) idx = i;
            HighRefreshRate.setTargetHz(presets[(idx + 1) % presets.length]);
            h.refresh();
        });
        addDivider(h, card);
        int curOrient = DisplayControls.orientationMode();
        addButtonRow(h, card, ChessI18n.t("Khóa xoay: ", "Orientation: ") + DisplayControls.orientationLabel(curOrient), v -> {
            DisplayControls.setOrientationMode((curOrient + 1) % 4);
            h.refresh();
        });
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Toàn màn hình Immersive", "Immersive Fullscreen"),
            DisplayControls.immersiveEnabled(), DisplayControls::setImmersiveEnabled);
        addDivider(h, card);
        addSliderRow(h, card, ChessI18n.t("Tỉ lệ cỡ chữ giao diện", "UI Font Scale"), 85, 135, TypographyAccessibility.fontScalePercent(), "%",
            TypographyAccessibility::setFontScalePercent, h::restartNeeded);
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Tọa độ ô cờ tương phản cao", "High-Contrast Square Coordinates"),
            TypographyAccessibility.rawHighContrastCoordinates(), TypographyAccessibility::setHighContrastCoordinates);
    }

    private static void renderSecurity(Host h) {
        addSection(h, ChessI18n.t("Khóa ứng dụng & Riêng tư Đa nhiệm", "App Lock & Recents Privacy"));
        LinearLayout card = addCard(h);
        addInfoRow(h, card, ChessI18n.t("Trạng thái mã PIN", "PIN Status"),
            BiometricAppLock.hasPin() ? ChessI18n.t("Đã thiết lập (PBKDF2-SHA256)", "Configured (PBKDF2-SHA256)") : ChessI18n.t("Dùng sinh trắc học hệ thống", "System Biometric / Device Credential"));
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Đặt hoặc đổi mã PIN dự phòng", "Set / Change Fallback PIN"), v -> {
            boolean hadPin = BiometricAppLock.hasPin();
            LinearLayout pinBox = new LinearLayout(h.activity());
            pinBox.setOrientation(LinearLayout.VERTICAL);
            EditText oldPinIn = hadPin ? new EditText(h.activity()) : null;
            if (oldPinIn != null) {
                oldPinIn.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
                oldPinIn.setHint(ChessI18n.t("Mã PIN hiện tại", "Current PIN"));
                pinBox.addView(oldPinIn);
            }
            EditText pinIn = new EditText(h.activity());
            pinIn.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
            pinIn.setHint(ChessI18n.t("Mã PIN mới (để trống để xóa PIN)", "New PIN (leave blank to clear)"));
            pinBox.addView(pinIn);
            AlertDialog pinDialog = new AlertDialog.Builder(h.activity())
                .setTitle(ChessI18n.t("Mã PIN Chess X0R", "Chess X0R PIN"))
                .setView(pinBox)
                .setPositiveButton(ChessI18n.t("Lưu", "Save"), (d, w) -> {
                    if (hadPin && !BiometricAppLock.verifyPin(oldPinIn.getText().toString())) {
                        Utils.toast(ChessI18n.t("Sai mã PIN hiện tại", "Incorrect current PIN"));
                        return;
                    }
                    BiometricAppLock.setPin(pinIn.getText().toString());
                    Utils.toast(ChessI18n.t("Đã cập nhật PIN", "PIN updated"));
                    h.refresh();
                })
                .setNegativeButton(ChessI18n.t("Hủy", "Cancel"), null)
                .create();
            BiometricAppLock.secureSensitiveDialog(pinDialog);
            pinDialog.show();
        });
        addDivider(h, card);
        addSliderRow(h, card, ChessI18n.t("Thời gian chờ khóa lại", "Relock Grace Delay"), 0, 300, BiometricAppLock.graceSeconds(), "s",
            BiometricAppLock::setGraceSeconds);
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Khiên Đa nhiệm & Chống chụp màn hình (FLAG_SECURE)", "Recents & Screenshot Shield (FLAG_SECURE)"),
            BiometricAppLock.recentsShieldEnabled(), BiometricAppLock::setRecentsShieldEnabled);
    }

    private static void renderStats(Host h) {
        addSection(h, ChessI18n.t("Thống kê ngoại tuyến 100%", "100% Offline Session Statistics"));
        LinearLayout card = addCard(h);
        addInfoRow(h, card, ChessI18n.t("Thời gian hôm nay", "Time Today"), SessionStats.formatDuration(SessionStats.todayMs()));
        addDivider(h, card);
        addInfoRow(h, card, ChessI18n.t("Tổng thời gian tích lũy", "All-Time Total"), SessionStats.formatDuration(SessionStats.totalMs()));
        addDivider(h, card);
        addInfoRow(h, card, ChessI18n.t("Số phiên ván cờ", "Game Sessions"), String.valueOf(SessionStats.gamesStarted()));
        addDivider(h, card);
        addInfoRow(h, card, ChessI18n.t("Phiên bài tập / Xem lại", "Puzzles / Reviews"),
            SessionStats.puzzleSessions() + " / " + SessionStats.reviewSessions());
        addDivider(h, card);
        addSliderRow(h, card, ChessI18n.t("Nhắc nghỉ Tilt Guard (0 = tắt)", "Tilt-Guard Break Alert (0 = off)"),
            0, 120, SessionStats.tiltGuardMinutes(), "m", SessionStats::setTiltGuardMinutes);
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Đặt lại thống kê cục bộ", "Reset Local Stats"), v -> {
            SessionStats.resetAllStats();
            Utils.toast(ChessI18n.t("Đã đặt lại thống kê", "Local stats cleared"));
            h.refresh();
        });
    }

    private static void renderLocalTitle(Host h) {
        addSection(h, ChessI18n.t("Danh hiệu hiển thị cục bộ (Chỉ trên máy bạn)", "Local Cosmetic Title Flair (On-Device Only)"));
        LinearLayout card = addCard(h);
        addInfoRow(h, card, ChessI18n.t("Tên tài khoản áp dụng", "Target Username"),
            LocalCustomTitle.targetUsername().isEmpty() ? ChessI18n.t("Chưa đặt", "Not set") : LocalCustomTitle.targetUsername());
        addDivider(h, card);
        addInfoRow(h, card, ChessI18n.t("Danh hiệu hiện tại", "Selected Badge"), LocalCustomTitle.customBadge());
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Chỉnh sửa Tên tài khoản & Danh hiệu", "Edit Username & Badge"), v -> {
            Activity act = h.activity();
            LinearLayout box = new LinearLayout(act);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(Utils.dp(20), Utils.dp(12), Utils.dp(20), Utils.dp(8));
            EditText userIn = new EditText(act);
            userIn.setHint(ChessI18n.t("Tên đăng nhập Chess.com của bạn", "Your Chess.com username"));
            userIn.setText(LocalCustomTitle.targetUsername());
            EditText badgeIn = new EditText(act);
            badgeIn.setHint("GM, IM, FM, X0R...");
            badgeIn.setText(LocalCustomTitle.customBadge());
            box.addView(userIn);
            box.addView(badgeIn);
            new AlertDialog.Builder(act)
                .setTitle(ChessI18n.t("Danh hiệu cục bộ", "Local Title Flair"))
                .setView(box)
                .setPositiveButton(ChessI18n.t("Lưu", "Save"), (d, w) -> {
                    String u = userIn.getText().toString().trim();
                    LocalCustomTitle.setTargetUsername(u);
                    LocalCustomTitle.setCustomBadge(badgeIn.getText().toString());
                    if (!u.isEmpty()) Features.setEnabled(Features.LOCAL_CUSTOM_TITLE, true);
                    h.restartNeeded();
                })
                .setNegativeButton(ChessI18n.t("Hủy", "Cancel"), null)
                .show();
        });

        addSection(h, ChessI18n.t("Chọn nhanh danh hiệu phổ biến", "Quick Badge Presets"));
        LinearLayout presetCard = addCard(h);
        String currentBadge = LocalCustomTitle.customBadge();
        for (int i = 0; i < LocalCustomTitle.PRESETS.length; i++) {
            String preset = LocalCustomTitle.PRESETS[i];
            if (i > 0) addDivider(h, presetCard);
            boolean chosen = preset.equals(currentBadge);
            addButtonRow(h, presetCard, preset + (chosen ? "  ✓" : ""), v -> {
                LocalCustomTitle.setCustomBadge(preset);
                if (!LocalCustomTitle.targetUsername().isEmpty()) {
                    Features.setEnabled(Features.LOCAL_CUSTOM_TITLE, true);
                }
                h.restartNeeded();
            });
        }
    }

    private static void renderCache(Host h) {
        CacheManager.StorageSummary sum = CacheManager.inspect(h.activity());
        addSection(h, ChessI18n.t("Dung lượng ngoại tuyến", "Offline Storage Breakdown"));
        LinearLayout card = addCard(h);
        addInfoRow(h, card, ChessI18n.t("Bộ nhớ đệm ứng dụng", "App Cache"), CacheManager.formatBytes(sum.appCacheBytes + sum.externalCacheBytes));
        addDivider(h, card);
        addInfoRow(h, card, ChessI18n.t("Dữ liệu Bài tập Lichess", "Lichess Puzzles DB"), CacheManager.formatBytes(sum.lichessPuzzlesBytes));
        addDivider(h, card);
        addInfoRow(h, card, ChessI18n.t("Phân tích đã lưu", "Saved Reviews"), CacheManager.formatBytes(sum.savedReviewsBytes));
        addDivider(h, card);
        addInfoRow(h, card, ChessI18n.t("Nhật ký chẩn đoán", "Diagnostic Logs"), CacheManager.formatBytes(sum.logsBytes));
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Dọn bộ nhớ đệm (An toàn)", "Clear App Cache (Safe)"), v -> {
            long freed = CacheManager.clearAppCache(h.activity());
            Utils.toast(ChessI18n.t("Đã giải phóng ", "Freed ") + CacheManager.formatBytes(freed));
            h.refresh();
        });
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Xóa nhật ký cục bộ", "Clear Local Logs"), v -> {
            long freed = CacheManager.clearLogs(h.activity());
            Utils.toast(ChessI18n.t("Đã xóa ", "Cleared ") + CacheManager.formatBytes(freed));
            h.refresh();
        });
        if (sum.savedReviewsBytes > 0) {
            addDivider(h, card);
            addButtonRow(h, card, ChessI18n.t("Xóa các phân tích ván đã lưu", "Clear Saved Game Reviews"), v -> {
                long freed = CacheManager.clearSavedReviews(h.activity());
                Utils.toast(ChessI18n.t("Đã xóa ", "Cleared ") + CacheManager.formatBytes(freed));
                h.refresh();
            });
        }
        if (Features.lichessPuzzlesPatched() && sum.lichessPuzzlesBytes > 64 * 1024L) {
            addDivider(h, card);
            addButtonRow(h, card, ChessI18n.t("Xóa kho bài tập Lichess ngoại tuyến", "Delete Offline Lichess Puzzles DB"), v -> {
                if (LichessPuzzles.deleting() || LichessPuzzles.downloadProgress() != null) {
                    Utils.toast(ChessI18n.t("Kho bài tập đang bận, thử lại sau giây lát...", "Puzzle database is busy, please wait..."));
                    return;
                }
                LichessPuzzles.deletePuzzles(() -> {
                    if (!h.activity().isFinishing() && !h.activity().isDestroyed()) {
                        h.refresh();
                    }
                });
                Utils.toast(ChessI18n.t("Đang xóa kho bài tập Lichess...", "Deleting offline Lichess puzzles..."));
                h.refresh();
            });
        }
    }

    private static void renderBackup(Host h) {
        addSection(h, ChessI18n.t("Sao lưu JSON & Chẩn đoán hệ thống", "JSON Backup & Live Diagnostics"));
        LinearLayout card = addCard(h);
        addInfoRow(h, card, ChessI18n.t("Bản vá hoạt động", "Active Patches"),
            Features.enabledCount() + " / " + Features.patchedCount());
        addDivider(h, card);
        addInfoRow(h, card, ChessI18n.t("Sự kiện Telemetry đã chặn", "Telemetry Events Blocked"),
            String.valueOf(TelemetryBlocker.blockedCount()));
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Xuất JSON cài đặt ra Clipboard (Tự lọc bí mật)", "Export Settings JSON to Clipboard (Secret-Safe)"), v -> {
            try {
                String json = BackupManager.exportJson();
                ClipboardManager cm = (ClipboardManager) h.activity().getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    ClipData clip = ClipData.newPlainText("Chess X0R Backup", json);
                    if (android.os.Build.VERSION.SDK_INT >= 24) {
                        android.os.PersistableBundle extras = new android.os.PersistableBundle();
                        extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                        clip.getDescription().setExtras(extras);
                    }
                    cm.setPrimaryClip(clip);
                    Utils.toast(ChessI18n.t("Đã sao chép bản sao lưu JSON!", "Settings JSON copied to clipboard!"));
                }
            } catch (Throwable ignored) {}
        });
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Khôi phục JSON từ Clipboard", "Import Settings JSON from Clipboard"), v -> {
            ClipboardManager cm = (ClipboardManager) h.activity().getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip() || cm.getPrimaryClip().getItemCount() == 0) {
                Utils.toast(ChessI18n.t("Clipboard trống", "Clipboard is empty"));
                return;
            }
            CharSequence txt = cm.getPrimaryClip().getItemAt(0).coerceToText(h.activity());
            try {
                int count = BackupManager.importJson(txt.toString());
                Utils.toast(ChessI18n.t("Đã khôi phục " + count + " cài đặt!", "Restored " + count + " settings!"));
                h.restartNeeded();
            } catch (Throwable t) {
                Utils.toast(ChessI18n.t("JSON không hợp lệ", "Invalid JSON backup"));
            }
        });
        if (Features.logsPatched()) {
            addDivider(h, card);
            addButtonRow(h, card, ChessI18n.t("Xem nhật ký ứng dụng (App Logs)", "Open Diagnostic App Logs"), v -> {
                h.activity().startActivity(new Intent(h.activity(), LogsActivity.class));
            });
        }
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Đặt lại mặc định an toàn", "Reset All Settings to Defaults"), v -> {
            BackupManager.resetSafeDefaults();
            Utils.toast(ChessI18n.t("Đã đặt lại mặc định", "Reset to safe defaults"));
            h.restartNeeded();
        });
    }

    // ---- Compact UI helpers ----
    private static void addSection(Host h, String title) {
        TextView tv = makeLabel(h.activity(), title, h.accent(), 13f, true);
        tv.setPadding(Utils.dp(20), Utils.dp(18), Utils.dp(20), Utils.dp(6));
        h.list().addView(tv);
    }

    private static void addCaption(Host h, String text) {
        TextView tv = makeLabel(h.activity(), text, SUB, 12.5f, false);
        tv.setPadding(Utils.dp(20), Utils.dp(8), Utils.dp(20), Utils.dp(8));
        h.list().addView(tv);
    }

    private static LinearLayout addCard(Host h) {
        LinearLayout card = new LinearLayout(h.activity());
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(h.cardColor());
        bg.setCornerRadius(Utils.dp(14));
        card.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(Utils.dp(14), Utils.dp(4), Utils.dp(14), Utils.dp(4));
        h.list().addView(card, lp);
        return card;
    }

    private static void addDivider(Host h, LinearLayout card) {
        View d = new View(h.activity());
        d.setBackgroundColor(h.lineColor());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Utils.dp(1)));
        lp.setMarginStart(Utils.dp(16));
        card.addView(d, lp);
    }

    private static LinearLayout makeRow(Context ctx) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Utils.dp(16), Utils.dp(13), Utils.dp(16), Utils.dp(13));
        return row;
    }

    private static TextView makeLabel(Context ctx, String txt, int color, float sp, boolean bold) {
        TextView tv = new TextView(ctx);
        tv.setText(txt);
        tv.setTextColor(color);
        tv.setTextSize(sp);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private static void addInfoRow(Host h, LinearLayout card, String label, String value) {
        LinearLayout row = makeRow(h.activity());
        row.addView(makeLabel(h.activity(), label, TEXT, 14.5f, false),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(makeLabel(h.activity(), value, h.accent(), 14f, true));
        card.addView(row);
    }

    private static void addButtonRow(Host h, LinearLayout card, String label, View.OnClickListener click) {
        LinearLayout row = makeRow(h.activity());
        row.addView(makeLabel(h.activity(), label, TEXT, 14.5f, true),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(makeLabel(h.activity(), "›", SUB, 20f, false));
        row.setOnClickListener(click);
        card.addView(row);
    }

    private static void addSwitchRow(Host h, LinearLayout card, String label, boolean initial, OnBool onBool) {
        LinearLayout row = makeRow(h.activity());
        row.addView(makeLabel(h.activity(), label, TEXT, 14.5f, false),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Switch sw = new Switch(h.activity());
        sw.setChecked(initial);
        sw.setOnCheckedChangeListener((b, c) -> onBool.accept(c));
        row.addView(sw);
        row.setOnClickListener(v -> sw.toggle());
        card.addView(row);
    }

    private static void addSliderRow(Host h, LinearLayout card, String label, int min, int max, int current, String unit, OnInt onInt) {
        addSliderRow(h, card, label, min, max, current, unit, onInt, null);
    }

    private static void addSliderRow(Host h, LinearLayout card, String label, int min, int max, int current, String unit, OnInt onInt, Runnable onStop) {
        LinearLayout col = new LinearLayout(h.activity());
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(Utils.dp(16), Utils.dp(12), Utils.dp(16), Utils.dp(12));
        TextView tv = makeLabel(h.activity(), label + ": " + current + unit, TEXT, 14.5f, false);
        SeekBar bar = new SeekBar(h.activity());
        bar.setMax(Math.max(1, max - min));
        bar.setProgress(Math.max(0, Math.min(max - min, current - min)));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int val = min + progress;
                tv.setText(label + ": " + val + unit);
                if (fromUser) onInt.accept(val);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                if (onStop != null) onStop.run();
            }
        });
        col.addView(tv);
        col.addView(bar);
        card.addView(col);
    }

    private interface OnBool { void accept(boolean v); }
    private interface OnInt { void accept(int v); }
}
