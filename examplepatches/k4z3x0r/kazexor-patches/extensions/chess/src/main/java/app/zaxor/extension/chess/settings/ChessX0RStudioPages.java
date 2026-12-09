package app.zaxor.extension.chess.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import app.zaxor.extension.chess.gamereview.LichessSecurity;
import app.zaxor.extension.chess.lichesspuzzle.LichessPuzzles;
import app.zaxor.extension.chess.logs.LogsActivity;
import app.zaxor.extension.chess.stockfish.BridgeBenchmark;
import app.zaxor.extension.chess.stockfish.BridgeDiscovery;
import app.zaxor.extension.chess.stockfish.BridgeSettings;
import app.zaxor.extension.chess.x0r.AudioHapticsControl;
import app.zaxor.extension.chess.x0r.BackupManager;
import app.zaxor.extension.chess.x0r.BiometricAppLock;
import app.zaxor.extension.chess.x0r.CacheManager;
import app.zaxor.extension.chess.x0r.ChessWaveVStudio;
import app.zaxor.extension.chess.x0r.CuratedPalettes;
import app.zaxor.extension.chess.x0r.DisplayControls;
import app.zaxor.extension.chess.x0r.FenStudyVault;
import app.zaxor.extension.chess.x0r.HighRefreshRate;
import app.zaxor.extension.chess.x0r.LocalCustomTitle;
import app.zaxor.extension.chess.x0r.NightDimmer;
import app.zaxor.extension.chess.x0r.SessionStats;
import app.zaxor.extension.chess.x0r.SoundPacks;
import app.zaxor.extension.chess.x0r.TelemetryBlocker;
import app.zaxor.extension.chess.x0r.TypographyAccessibility;
import app.zaxor.extension.chess.x0r.ZenMode;

/**
 * Modular sub-page renderers for all Chess X0R Studio configuration pages,
 * unified on the Royal Atelier Design System (StudioThemeEngine + StudioComponents).
 */
final class ChessX0RStudioPages {
    interface Host {
        Activity activity();
        LinearLayout list();
        StudioThemeEngine.Tokens tokens();
        void refresh();
        void restartNeeded();
    }

    private ChessX0RStudioPages() {}

    static String titleFor(String page) {
        if (Features.PAGE_STUDIO_THEME.equals(page)) return ChessI18n.t("Giao diện Chess X0R Studio", "Studio Appearance");
        if (Features.PAGE_ABOUT.equals(page)) return ChessI18n.t("Bảng điều khiển & Thông tin", "Dashboard & About");
        if (Features.PAGE_PALETTE.equals(page)) return ChessI18n.t("Bảng màu tối & AMOLED", "AMOLED & Dark Palettes");
        if (Features.PAGE_COMPUTER_REVIEW.equals(page)) return ChessI18n.t("Stockfish trên Máy tính (LAN)", "Stockfish on PC (LAN)");
        if (Features.PAGE_DISCORD.equals(page)) return "Discord Rich Presence";
        if (Features.PAGE_ZEN.equals(page)) return ChessI18n.t("Chế độ Thiền (Zen Mode)", "Zen / Focus Mode");
        if (Features.PAGE_DIMMER.equals(page)) return ChessI18n.t("Lọc đêm & Giảm sáng sâu", "Night Dimmer & Filter");
        if (Features.PAGE_AUDIO.equals(page)) return ChessI18n.t("Âm lượng & Đọc nước đi", "Audio & Move Speech");
        if (Features.PAGE_DISPLAY.equals(page)) return ChessI18n.t("Màn hình, 120Hz & Cỡ chữ", "Display, 120Hz & Font");
        if (Features.PAGE_SECURITY.equals(page)) return ChessI18n.t("Bảo mật & Khóa ứng dụng", "Security & App Lock");
        if (Features.PAGE_STATS.equals(page)) return ChessI18n.t("Thống kê phiên & Tilt Guard", "Session Stats & Tilt Guard");
        if (Features.PAGE_STUDY_VAULT.equals(page)) return ChessI18n.t("Kho thế cờ học tập (Study Vault)", "FEN Study Bookmarks Vault");
        if (Features.PAGE_TITLE.equals(page)) return ChessI18n.t("Danh hiệu cục bộ (Local)", "Local Cosmetic Title");
        if (Features.PAGE_CACHE.equals(page)) return ChessI18n.t("Bộ nhớ đệm & Lưu trữ", "Storage & Cache Manager");
        if (Features.PAGE_BACKUP.equals(page)) return ChessI18n.t("Sao lưu & Chẩn đoán", "Backup & Diagnostics");
        return null;
    }

    static boolean render(String page, Host h) {
        if (Features.PAGE_STUDIO_THEME.equals(page)) { StudioAppearancePage.renderThemeCustomizer(h); return true; }
        if (Features.PAGE_ABOUT.equals(page)) { StudioAppearancePage.renderAboutDashboard(h); return true; }
        if (Features.PAGE_PALETTE.equals(page)) { renderPalettes(h); return true; }
        if (Features.PAGE_COMPUTER_REVIEW.equals(page)) { renderComputerReview(h); return true; }
        if (Features.PAGE_DISCORD.equals(page)) { renderDiscord(h); return true; }
        if (Features.PAGE_ZEN.equals(page)) { renderZen(h); return true; }
        if (Features.PAGE_DIMMER.equals(page)) { renderDimmer(h); return true; }
        if (Features.PAGE_AUDIO.equals(page)) { renderAudio(h); return true; }
        if (Features.PAGE_DISPLAY.equals(page)) { renderDisplay(h); return true; }
        if (Features.PAGE_SECURITY.equals(page)) { renderSecurity(h); return true; }
        if (Features.PAGE_STATS.equals(page)) { renderStats(h); return true; }
        if (Features.PAGE_STUDY_VAULT.equals(page)) { renderStudyVault(h); return true; }
        if (Features.PAGE_TITLE.equals(page)) { renderLocalTitle(h); return true; }
        if (Features.PAGE_CACHE.equals(page)) { renderCache(h); return true; }
        if (Features.PAGE_BACKUP.equals(page)) { renderBackup(h); return true; }
        return false;
    }

    // ---- 1. Chess.com App Dark Palettes ----

    private static void renderPalettes(Host h) {
        Activity act = h.activity();
        StudioThemeEngine.Tokens t = h.tokens();
        addSection(h, ChessI18n.t("Chọn bảng màu tối cho Chess.com (6 chủ đề)", "Choose Chess.com Dark Palette (6 Themes)"), t.accent, t.accentSecondary);
        LinearLayout card = addCard(h);
        String current = CuratedPalettes.selectedId();
        for (int i = 0; i < CuratedPalettes.PALETTES.length; i++) {
            CuratedPalettes.Palette pal = CuratedPalettes.PALETTES[i];
            if (i > 0) addDivider(h, card);
            boolean chosen = pal.id.equals(current);
            LinearLayout row = makeRow(act, t);
            row.setBackground(StudioComponents.rowRipple(t));

            LinearLayout swatchGroup = new LinearLayout(act);
            swatchGroup.setOrientation(LinearLayout.HORIZONTAL);
            swatchGroup.setGravity(Gravity.CENTER_VERTICAL);
            swatchGroup.setBackground(StudioComponents.roundedRect(
                pal.background, StudioComponents.dp(act, 10),
                chosen ? StudioComponents.dp(act, 2) : Math.max(1, StudioComponents.dp(act, 1)),
                chosen ? t.accent : StudioThemeEngine.withAlpha(pal.accentHint, 0x88)));
            swatchGroup.setPadding(StudioComponents.dp(act, 4), StudioComponents.dp(act, 4),
                StudioComponents.dp(act, 4), StudioComponents.dp(act, 4));
            View c1 = new View(act);
            c1.setBackground(StudioComponents.roundedRect(pal.card, StudioComponents.dp(act, 5), 0, 0));
            swatchGroup.addView(c1, new LinearLayout.LayoutParams(StudioComponents.dp(act, 14), StudioComponents.dp(act, 20)));
            View c2 = new View(act);
            c2.setBackground(StudioComponents.roundedRect(pal.accentHint, StudioComponents.dp(act, 5), 0, 0));
            LinearLayout.LayoutParams c2Lp = new LinearLayout.LayoutParams(StudioComponents.dp(act, 14), StudioComponents.dp(act, 20));
            c2Lp.setMarginStart(StudioComponents.dp(act, 3));
            swatchGroup.addView(c2, c2Lp);
            LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            swLp.setMarginEnd(StudioComponents.dp(act, 12));
            row.addView(swatchGroup, swLp);

            LinearLayout txt = new LinearLayout(act);
            txt.setOrientation(LinearLayout.VERTICAL);
            txt.addView(StudioComponents.text(act, pal.name(), 15f, chosen ? t.accent : t.textPrimary, chosen));
            txt.addView(StudioComponents.text(act,
                String.format(Locale.ROOT, "#%06X · #%06X · #%06X", pal.background & 0xFFFFFF, pal.card & 0xFFFFFF, pal.accentHint & 0xFFFFFF),
                11.5f, t.textSecondary, false));
            row.addView(txt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            if (chosen) {
                row.addView(StudioComponents.badgePill(act, ChessI18n.t("Đang dùng", "Active"), t.accentContainer, t.accent));
            }
            row.setOnClickListener(v -> {
                StudioComponents.hapticTap(v, t);
                CuratedPalettes.setSelectedId(pal.id);
                h.restartNeeded();
            });
            card.addView(row);
        }
        addCaption(h, ChessI18n.t("Khởi động lại ứng dụng để áp dụng toàn bộ bảng màu tối mới cho các màn hình Chess.com.",
            "Restart Chess.com to apply the selected palette across all host app screens."));

        TextView studioBtn = StudioComponents.secondaryButton(act, t,
            ChessI18n.t("Mở Tùy chỉnh Giao diện Chess X0R Studio (10 chủ đề + Light/Glass) ›",
                "Open Chess X0R Studio Theme Engine (10 Themes + Light/Glass) ›"),
            v -> act.startActivity(new Intent(act, ChessX0RSettingsActivity.class)
                .putExtra(ChessX0RSettingsActivity.EXTRA_PAGE, Features.PAGE_STUDIO_THEME)));
        h.list().addView(studioBtn, StudioComponents.cardParams(act, t, 8));
    }

    // ---- 2. Computer Review (LAN sf-bridge) ----

    private static void renderComputerReview(Host h) {
        Activity act = h.activity();
        StudioThemeEngine.Tokens t = h.tokens();
        addSection(h, ChessI18n.t("Kết nối sf-bridge qua Wi-Fi", "LAN sf-bridge Connection"), t.accent, t.accentSecondary);
        LinearLayout card = addCard(h);
        addInfoRow(h, card, ChessI18n.t("Địa chỉ hiện tại", "Current Host"),
            BridgeSettings.configured() ? BridgeSettings.address() : ChessI18n.t("Chưa thiết lập", "Not configured"));
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Nhập IP & Cổng máy tính", "Set Computer Host & Port"),
            ChessI18n.t("Chỉ cho phép địa chỉ mạng LAN cục bộ (chống SSRF)", "Strictly restricted to RFC1918 local LAN addresses"),
            StudioIcons.IC_SLIDERS, 0xFF10B981, 0xFF06B6D4, v -> promptBridgeHost(h));
        if (Features.networkScanPatched()) {
            addDivider(h, card);
            addButtonRow(h, card, ChessI18n.t("Tự động quét mạng Wi-Fi tìm sf-bridge", "Scan Wi-Fi Network for sf-bridge"),
                ChessI18n.t("Tự phát hiện máy tính chạy sf-bridge cùng mạng", "Auto-discover sf-bridge servers on your subnet"),
                StudioIcons.IC_SEARCH, 0xFF3B82F6, 0xFF06B6D4, v -> {
                    Utils.toast(ChessI18n.t("Đang quét mạng LAN...", "Scanning local Wi-Fi..."));
                    new Thread(() -> {
                        BridgeDiscovery.Result res = BridgeDiscovery.find(BridgeSettings.port());
                        act.runOnUiThread(() -> {
                            if (act.isFinishing() || act.isDestroyed()) return;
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
                null, BridgeSettings.autoScan(), BridgeSettings::setAutoScan);
        }
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Đo tốc độ kết nối (Benchmark)", "Run Connection Benchmark"),
            ChessI18n.t("Kiểm tra độ trễ & nút/giây từ PC", "Measure LAN latency and nodes/sec from your PC"),
            StudioIcons.IC_BOLT, 0xFFF59E0B, 0xFFEA580C, v -> {
                Utils.toast(ChessI18n.t("Đang kiểm tra tốc độ...", "Running benchmark..."));
                new Thread(() -> {
                    String msg;
                    try {
                        BridgeBenchmark.Report rep = BridgeBenchmark.run();
                        msg = rep == null ? "Benchmark failed" : rep.toString();
                    } catch (Throwable ex) {
                        msg = ex.getMessage() == null ? "Benchmark failed" : ex.getMessage();
                    }
                    final String finalMsg = msg;
                    act.runOnUiThread(() -> {
                        if (!act.isFinishing() && !act.isDestroyed()) Utils.toast(finalMsg);
                    });
                }, "X0RBridgeBench").start();
            });

        addSection(h, ChessI18n.t("Hiệu năng Stockfish trên Máy tính", "Computer Stockfish Tuning"), t.accent, t.accentSecondary);
        LinearLayout tuneCard = addCard(h);
        int pcDepth = GameReview.computerDepthIndex();
        addCycleRow(h, tuneCard,
            ChessI18n.t("Độ sâu phân tích PC: ", "PC Review Depth: ") + GameReview.REVIEW_DEPTH_NAMES[pcDepth],
            GameReview.REVIEW_DEPTH_NAMES[pcDepth],
            () -> {
                GameReview.setComputerDepthIndex((pcDepth + 1) % GameReview.REVIEW_DEPTH_NAMES.length);
                h.refresh();
            });
        addDivider(h, tuneCard);
        int curThreads = BridgeSettings.threads();
        int[] threadPresets = {0, 2, 4, 8, 16, 32};
        String threadVal = curThreads == 0 ? "Auto" : String.valueOf(curThreads);
        addCycleRow(h, tuneCard,
            ChessI18n.t("Số luồng CPU (Threads): ", "CPU Threads: ") + threadVal,
            threadVal,
            () -> {
                int idx = 0;
                for (int i = 0; i < threadPresets.length; i++) if (threadPresets[i] == curThreads) idx = i;
                BridgeSettings.setThreads(threadPresets[(idx + 1) % threadPresets.length]);
                h.refresh();
            });
        addDivider(h, tuneCard);
        int curHash = BridgeSettings.hashMb();
        int[] hashPresets = {0, 64, 256, 512, 1024, 2048};
        String hashVal = curHash == 0 ? "Auto" : (curHash + " MB");
        addCycleRow(h, tuneCard,
            ChessI18n.t("Bộ nhớ Hash: ", "Hash Memory: ") + hashVal,
            hashVal,
            () -> {
                int idx = 0;
                for (int i = 0; i < hashPresets.length; i++) if (hashPresets[i] == curHash) idx = i;
                BridgeSettings.setHashMb(hashPresets[(idx + 1) % hashPresets.length]);
                h.refresh();
            });

        List<String> savedHosts = BridgeSettings.saved();
        if (!savedHosts.isEmpty()) {
            addSection(h, ChessI18n.t("Máy tính đã lưu trong mạng LAN", "Saved LAN Computers"), t.accent, t.accentSecondary);
            LinearLayout savedCard = addCard(h);
            for (int i = 0; i < savedHosts.size(); i++) {
                String addr = savedHosts.get(i);
                if (i > 0) addDivider(h, savedCard);
                boolean active = addr.equals(BridgeSettings.address());
                addCycleRow(h, savedCard, addr,
                    active ? ChessI18n.t("Đang dùng", "Active") : ChessI18n.t("Chọn", "Use"),
                    () -> {
                        BridgeSettings.use(addr);
                        h.refresh();
                    });
            }
            addDivider(h, savedCard);
            addButtonRow(h, savedCard, ChessI18n.t("Xóa danh sách máy đã lưu", "Forget Saved Computers"),
                null, StudioIcons.IC_BROOM, 0xFFEC4899, 0xFFF43F5E, v -> {
                    BridgeSettings.forgetAll();
                    h.refresh();
                });
        }
    }

    private static void promptBridgeHost(Host h) {
        Activity act = h.activity();
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        StudioThemeEngine.Tokens t = h.tokens();
        LinearLayout box = new LinearLayout(act);
        box.setOrientation(LinearLayout.VERTICAL);

        EditText hostIn = styledInput(act, t, "192.168.1.10", BridgeSettings.host(), InputType.TYPE_CLASS_TEXT);
        EditText portIn = styledInput(act, t, "7892", String.valueOf(BridgeSettings.port()), InputType.TYPE_CLASS_NUMBER);
        EditText tokenIn = styledInput(act, t, "Token (optional)", BridgeSettings.token(),
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);

        box.addView(StudioComponents.text(act, ChessI18n.t("Địa chỉ IP LAN", "LAN IP Address"), 12.5f, t.textSecondary, true));
        box.addView(hostIn, inputParams(act, 4, 10));
        box.addView(StudioComponents.text(act, ChessI18n.t("Cổng (Port)", "Port"), 12.5f, t.textSecondary, true));
        box.addView(portIn, inputParams(act, 4, 10));
        box.addView(StudioComponents.text(act, "Auth Token", 12.5f, t.textSecondary, true));
        box.addView(tokenIn, inputParams(act, 4, 14));

        Dialog[] holder = new Dialog[1];
        TextView saveBtn = StudioComponents.primaryButton(act, t, ChessI18n.t("Lưu cấu hình", "Save Host"), v -> {
            BridgeSettings.setHost(hostIn.getText().toString().trim());
            try {
                BridgeSettings.setPort(Integer.parseInt(portIn.getText().toString().trim()));
            } catch (Throwable ignored) {}
            BridgeSettings.setToken(tokenIn.getText().toString().trim());
            if (holder[0] != null) holder[0].dismiss();
            h.refresh();
        });
        box.addView(saveBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        Dialog dlg = StudioComponents.createBottomSheet(act, t, "sf-bridge (LAN)",
            ChessI18n.t("Kết nối Stockfish chạy trên PC trong mạng Wi-Fi cục bộ", "Connect to Stockfish running on your desktop PC"), box);
        if (dlg == null) return;
        holder[0] = dlg;
        BiometricAppLock.secureSensitiveDialog(dlg);
        dlg.show();
    }

    // ---- 3. Discord Rich Presence ----

    private static void renderDiscord(Host h) {
        Activity act = h.activity();
        StudioThemeEngine.Tokens t = h.tokens();
        addSection(h, "Discord Rich Presence", t.accent, t.accentSecondary);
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
            ChessI18n.t("Tùy chọn đăng nhập qua trang OAuth chính thức của Discord", "Opt-in via Discord's official OAuth page"),
            StudioIcons.IC_GLOBE, 0xFF6366F1, 0xFF8B5CF6,
            v -> {
                if (DiscordAuth.linked()) {
                    DiscordAuth.signOut();
                    DiscordPresence.refresh();
                    h.refresh();
                } else if (!DiscordAuth.configured(act)) {
                    Utils.toast(ChessI18n.t(
                        "Chưa cấu hình Discord Client ID khi vá APK",
                        "Discord Client ID was not configured when patching"
                    ));
                } else {
                    try {
                        String url = DiscordAuth.begin(act);
                        if (LichessSecurity.isSafeExternalBrowserUrl(url)) {
                            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                            intent.addCategory(Intent.CATEGORY_BROWSABLE);
                            act.startActivity(intent);
                        }
                    } catch (Throwable ex) {
                        Utils.logError("Discord login launch failed", ex);
                    }
                }
            });
        addDivider(h, card);
        addCycleRow(h, card, ChessI18n.t("Trạng thái hiển thị: ", "Online status: ") + DiscordSettings.status(),
            DiscordSettings.status().toUpperCase(Locale.ROOT),
            () -> {
                String[] statuses = {"online", "idle", "dnd"};
                int idx = 0;
                for (int i = 0; i < statuses.length; i++) if (statuses[i].equals(DiscordSettings.status())) idx = i;
                DiscordSettings.setStatus(statuses[(idx + 1) % statuses.length]);
                DiscordPresence.refresh();
                h.refresh();
            });
    }

    // ---- 4. Zen Mode ----

    private static void renderZen(Host h) {
        StudioThemeEngine.Tokens t = h.tokens();
        addSection(h, ChessI18n.t("Tùy chọn tập trung trong ván đấu", "In-Game Focus Controls"), t.accent, t.accentSecondary);
        LinearLayout card = addCard(h);
        addSwitchRow(h, card, ChessI18n.t("Ẩn Elo & Thông số đối thủ", "Hide Opponent Ratings"),
            ChessI18n.t("Không nhìn điểm số để tránh tâm lý e ngại hay chủ quan", "Remove rating pressure while playing"),
            ZenMode.hideRatings(), ZenMode::setHideRatings);
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Ẩn bong bóng chat", "Hide Chat Bubbles"),
            ChessI18n.t("Chặn toàn bộ tin nhắn gây phân tâm trong trận", "Hide incoming chat distractions during games"),
            ZenMode.hideChat(), ZenMode::setHideChat);
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Ẩn huy hiệu giải đấu / League", "Hide League & Trophy Badges"),
            null, ZenMode.hideLeague(), ZenMode::setHideLeague);
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Ẩn đồng hồ thi đấu (Chống áp lực thời gian)", "Hide Match Clocks (Zero Time Pressure)"),
            ChessI18n.t("Giữ nguyên bố cục bằng View.INVISIBLE, không phá lưới giao diện", "Preserves ConstraintLayout alignment cleanly"),
            ZenMode.hideClocks(), ZenMode::setHideClocks);
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Ẩn tên & ảnh đại diện (Thiền tuyệt đối)", "Hide Player Name & Avatar (Full Blind-Opponent Zen)"),
            ChessI18n.t("Chỉ còn bàn cờ và thế cờ thuần túy trước mắt bạn", "Pure board and position with zero opponent identity"),
            ZenMode.hideIdentity(), ZenMode::setHideIdentity);
    }

    // ---- 5. Night Dimmer ----

    private static void renderDimmer(Host h) {
        StudioThemeEngine.Tokens t = h.tokens();
        addSection(h, ChessI18n.t("Độ mờ & Lọc ánh sáng xanh", "Dimmer Intensity & Blue-Light Filter"), t.accent, t.accentSecondary);
        LinearLayout card = addCard(h);
        card.addView(StudioComponents.sliderRow(h.activity(), t,
            ChessI18n.t("Mức giảm sáng", "Dim Intensity"), 10, 75, NightDimmer.dimPercent(), "%",
            pct -> {
                NightDimmer.setDimPercent(pct);
                NightDimmer.apply(h.activity());
            }, null));
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Tông hổ phách lọc ánh sáng xanh", "Warm Amber Blue-Light Filter"),
            ChessI18n.t("Dịu mắt tối đa khi chơi cờ khuya trên màn hình OLED", "Reduces eye strain for late-night OLED sessions"),
            NightDimmer.warmFilter(), v -> { NightDimmer.setWarmFilter(v); NightDimmer.apply(h.activity()); });
        addDivider(h, card);
        int sH = NightDimmer.startHour();
        int eH = NightDimmer.endHour();
        String schedLabel = String.format(Locale.US, "%02d:00–%02d:00", sH, eH);
        addSwitchRow(h, card, ChessI18n.t("Tự động bật ban đêm (" + schedLabel + ")", "Auto Night Schedule (" + schedLabel + ")"),
            null, NightDimmer.scheduled(), v -> { NightDimmer.setScheduled(v); NightDimmer.apply(h.activity()); });
        addDivider(h, card);
        addCycleRow(h, card, ChessI18n.t("Giờ bắt đầu lọc đêm: ", "Schedule Start Hour: ") + String.format(Locale.US, "%02d:00", sH),
            String.format(Locale.US, "%02d:00", sH), () -> {
                NightDimmer.setStartHour((sH + 1) % 24);
                h.refresh();
            });
        addDivider(h, card);
        addCycleRow(h, card, ChessI18n.t("Giờ tắt lọc đêm: ", "Schedule End Hour: ") + String.format(Locale.US, "%02d:00", eH),
            String.format(Locale.US, "%02d:00", eH), () -> {
                NightDimmer.setEndHour((eH + 1) % 24);
                h.refresh();
            });
    }

    // ---- 6. Audio, TTS & 6 Custom Sound Packs ----

    private static String soundPackSubtitle(String id) {
        if (SoundPacks.PACK_WOODEN.equals(id)) return ChessI18n.t("Tiếng gỗ trầm ấm như bàn cờ thi đấu OTB", "Warm tactile wooden tournament piece clack");
        if (SoundPacks.PACK_LICHESS.equals(id)) return ChessI18n.t("Gọn sắc, dứt khoát phong cách Lichess", "Crisp low-latency Lichess-style snap");
        if (SoundPacks.PACK_MARBLE.equals(id)) return ChessI18n.t("Âm đá cẩm thạch trong trẻo, vang nhẹ", "Resonant polished marble click");
        if (SoundPacks.PACK_FELT.equals(id)) return ChessI18n.t("Âm nỉ êm dịu, phù hợp đánh cờ đêm khuya", "Soft muted felt thud for quiet late-night play");
        if (SoundPacks.PACK_RETRO.equals(id)) return ChessI18n.t("Tổng hợp chiptune 8-bit cổ điển vui tai", "Classic retro 8-bit chiptune synthesizer");
        return ChessI18n.t("Bộ âm thanh mặc định gốc của Chess.com", "Original stock Chess.com sound bank");
    }

    private static void renderAudio(Host h) {
        Activity act = h.activity();
        StudioThemeEngine.Tokens t = h.tokens();
        addSection(h, ChessI18n.t("Âm thanh bàn cờ & Đọc nước đi TTS", "Board Audio & Voice Announcements"), t.accent, t.accentSecondary);
        LinearLayout card = addCard(h);
        card.addView(StudioComponents.sliderRow(act, t,
            ChessI18n.t("Âm lượng quân cờ", "Move Sound Volume"), 0, 100, AudioHapticsControl.soundVolumePercent(), "%",
            AudioHapticsControl::setSoundVolumePercent, null));
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Đọc tọa độ khi chạm ô (a1–h8)", "Speak Tapped Square Coordinates"),
            null, Speech.rawSpeakCoordinates(), Speech::setSpeakCoordinates);
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Đọc nước đi vừa đánh (VI/EN)", "Speak Played Move Notation (VI/EN)"),
            null, Speech.rawSpeakNotation(), Speech::setSpeakNotation);

        if (Features.soundPacksPatched()) {
            addSection(h, ChessI18n.t("Bộ âm thanh bàn cờ tùy chọn (Đổi nóng)", "Custom Board Sound Packs (Live Switch)"), t.accent, t.accentSecondary);
            LinearLayout packCard = addCard(h);
            String curPack = SoundPacks.currentPackId();
            int[][] packPalettes = {
                {0xFF64748B, 0xFF94A3B8},
                {0xFFD97706, 0xFFB45309},
                {0xFF10B981, 0xFF06B6D4},
                {0xFF3B82F6, 0xFF6366F1},
                {0xFF8B5CF6, 0xFFEC4899},
                {0xFFF43F5E, 0xFFF59E0B}
            };
            for (int i = 0; i < SoundPacks.PACK_IDS.length; i++) {
                String id = SoundPacks.PACK_IDS[i];
                if (i > 0) addDivider(h, packCard);
                boolean chosen = id.equals(curPack);
                int[] cols = packPalettes[i % packPalettes.length];
                LinearLayout row = makeRow(act, t);
                row.setBackground(StudioComponents.rowRipple(t));

                FrameLayout badge = StudioComponents.iconBadge(act, t,
                    StudioIcons.create(StudioIcons.IC_SOUND, Color.WHITE), cols[0], cols[1], 36);
                LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(StudioComponents.dp(act, 36), StudioComponents.dp(act, 36));
                bLp.setMarginEnd(StudioComponents.dp(act, 12));
                row.addView(badge, bLp);

                LinearLayout txts = new LinearLayout(act);
                txts.setOrientation(LinearLayout.VERTICAL);
                txts.addView(StudioComponents.text(act, SoundPacks.packLabel(id), 14.5f, chosen ? t.accent : t.textPrimary, true));
                TextView sub = StudioComponents.text(act, soundPackSubtitle(id), 12f, t.textSecondary, false);
                sub.setPadding(0, StudioComponents.dp(act, 2), 0, 0);
                txts.addView(sub);
                row.addView(txts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                if (chosen) {
                    row.addView(StudioComponents.badgePill(act, ChessI18n.t("Đang bật", "Active"), t.accentContainer, t.accent));
                } else {
                    View ring = new View(act);
                    int rSz = StudioComponents.dp(act, 20);
                    ring.setBackground(StudioComponents.roundedRect(Color.TRANSPARENT, rSz / 2f,
                        Math.max(1, StudioComponents.dp(act, 1.5f)), StudioThemeEngine.withAlpha(t.textMuted, 0x55)));
                    row.addView(ring, new LinearLayout.LayoutParams(rSz, rSz));
                }
                row.setOnClickListener(v -> {
                    StudioComponents.hapticTap(v, t);
                    SoundPacks.setPackId(id);
                    h.refresh();
                    if (!SoundPacks.PACK_STOCK.equals(id)) {
                        SoundPacks.previewCurrentPack(act);
                    }
                });
                packCard.addView(row);
            }

            // Crisp vector IC_PLAY icon — zero raw system emoji!
            LinearLayout previewBtn = StudioComponents.primaryButton(act, t, StudioIcons.IC_PLAY,
                ChessI18n.t("Nghe thử bộ âm thanh hiện tại (Đi → Ăn → Chiếu)",
                    "Preview Selected Sound Pack (Move → Capture → Check)"),
                v -> SoundPacks.previewCurrentPack(act));
            h.list().addView(previewBtn, StudioComponents.cardParams(act, t, 10));
        }
    }

    // ---- 7. Display, 120Hz & Font ----

    private static void renderDisplay(Host h) {
        Activity act = h.activity();
        StudioThemeEngine.Tokens t = h.tokens();
        addSection(h, ChessI18n.t("Hiển thị, 120Hz & Trợ năng", "Display, 120Hz & Accessibility"), t.accent, t.accentSecondary);
        LinearLayout card = addCard(h);
        int curHz = HighRefreshRate.targetHz();
        String hzLabel = curHz == 0 ? ChessI18n.t("Tối đa phần cứng", "Max Hardware Hz") : (curHz + " Hz");
        addCycleRow(h, card, ChessI18n.t("Tần số quét mục tiêu: ", "Target Refresh Rate: ") + hzLabel, hzLabel, () -> {
            int[] presets = HighRefreshRate.PRESETS;
            int idx = 0;
            for (int i = 0; i < presets.length; i++) if (presets[i] == curHz) idx = i;
            HighRefreshRate.setTargetHz(presets[(idx + 1) % presets.length]);
            h.refresh();
        });
        addDivider(h, card);
        int curOrient = DisplayControls.orientationMode();
        String orientLabel = DisplayControls.orientationLabel(curOrient);
        addCycleRow(h, card, ChessI18n.t("Khóa xoay: ", "Orientation: ") + orientLabel, orientLabel, () -> {
            DisplayControls.setOrientationMode((curOrient + 1) % 4);
            h.refresh();
        });
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Toàn màn hình Immersive", "Immersive Fullscreen"),
            ChessI18n.t("Ẩn thanh trạng thái và thanh điều hướng để mở rộng bàn cờ", "Hide system bars for maximum board viewport"),
            DisplayControls.immersiveEnabled(), DisplayControls::setImmersiveEnabled);
        addDivider(h, card);
        card.addView(StudioComponents.sliderRow(act, t,
            ChessI18n.t("Tỉ lệ cỡ chữ giao diện", "UI Font Scale"), 85, 135, TypographyAccessibility.fontScalePercent(), "%",
            TypographyAccessibility::setFontScalePercent, h::restartNeeded));
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Tọa độ ô cờ tương phản cao", "High-Contrast Square Coordinates"),
            null, TypographyAccessibility.rawHighContrastCoordinates(), TypographyAccessibility::setHighContrastCoordinates);
    }

    // ---- 8. Security & App Lock ----

    private static void renderSecurity(Host h) {
        Activity act = h.activity();
        StudioThemeEngine.Tokens t = h.tokens();
        addSection(h, ChessI18n.t("Khóa ứng dụng & Riêng tư Đa nhiệm", "App Lock & Recents Privacy"), 0xFFEC4899, 0xFFF43F5E);
        LinearLayout card = addCard(h);
        addInfoRow(h, card, ChessI18n.t("Trạng thái mã PIN", "PIN Status"),
            BiometricAppLock.hasPin() ? ChessI18n.t("Đã thiết lập (PBKDF2-SHA256)", "Configured (PBKDF2-SHA256)") : ChessI18n.t("Dùng sinh trắc học hệ thống", "System Biometric / Device Credential"));
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Đặt hoặc đổi mã PIN dự phòng", "Set / Change Fallback PIN"),
            ChessI18n.t("Băm PBKDF2-SHA256 100.000 vòng · Khóa 30s sau 5 lần sai", "PBKDF2-SHA256 100k rounds · 30s lockout after 5 fails"),
            StudioIcons.IC_LOCK, 0xFFEC4899, 0xFFF43F5E, v -> {
                Runnable openPinDialog = () -> {
                    if (act.isFinishing() || act.isDestroyed()) return;
                    boolean hadPin = BiometricAppLock.hasPin();
                    LinearLayout pinBox = new LinearLayout(act);
                    pinBox.setOrientation(LinearLayout.VERTICAL);
                    EditText oldPinIn = hadPin ? styledInput(act, t, ChessI18n.t("Mã PIN hiện tại", "Current PIN"), "",
                        InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD) : null;
                    if (oldPinIn != null) {
                        pinBox.addView(oldPinIn, inputParams(act, 0, 10));
                    }
                    EditText pinIn = styledInput(act, t, ChessI18n.t("Mã PIN mới (để trống để xóa PIN)", "New PIN (leave blank to clear)"), "",
                        InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
                    pinBox.addView(pinIn, inputParams(act, 0, 14));

                    Dialog[] dlgHolder = new Dialog[1];
                    TextView saveBtn = StudioComponents.primaryButton(act, t, ChessI18n.t("Lưu mã PIN", "Save PIN"), btn -> {
                        if (hadPin && !BiometricAppLock.verifyPin(oldPinIn.getText().toString())) {
                            long lockSec = BiometricAppLock.getPinLockoutRemainingSeconds();
                            if (lockSec > 0) {
                                Utils.toast(ChessI18n.t("Thử lại sau " + lockSec + " giây", "Locked out — retry in " + lockSec + "s"));
                            } else {
                                Utils.toast(ChessI18n.t("Sai mã PIN hiện tại", "Incorrect current PIN"));
                            }
                            return;
                        }
                        BiometricAppLock.setPin(pinIn.getText().toString());
                        Utils.toast(ChessI18n.t("Đã cập nhật PIN", "PIN updated"));
                        if (dlgHolder[0] != null) dlgHolder[0].dismiss();
                        h.refresh();
                    });
                    pinBox.addView(saveBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                    Dialog pinDlg = StudioComponents.createBottomSheet(act, t,
                        ChessI18n.t("Mã PIN Chess X0R", "Chess X0R PIN"),
                        ChessI18n.t("Bảo vệ bằng FLAG_SECURE chống chụp màn hình", "Protected by FLAG_SECURE screenshot shield"), pinBox);
                    if (pinDlg == null) return;
                    dlgHolder[0] = pinDlg;
                    BiometricAppLock.secureSensitiveDialog(pinDlg);
                    pinDlg.show();
                };
                if (BiometricAppLock.enabled() && !BiometricAppLock.hasPin()) {
                    BiometricAppLock.confirmSensitiveChange(act, openPinDialog, null);
                } else {
                    openPinDialog.run();
                }
            });
        addDivider(h, card);
        // P0 Fix: Commit sensitive Relock Grace Delay ONLY onStopTrackingTouch (never auth-storm mid-drag!)
        final int[] pendingSec = {BiometricAppLock.graceSeconds()};
        card.addView(StudioComponents.sliderRow(act, t,
            ChessI18n.t("Thời gian chờ khóa lại", "Relock Grace Delay"), 0, 300, pendingSec[0], "s",
            sec -> pendingSec[0] = sec,
            () -> {
                int target = pendingSec[0];
                if (target == BiometricAppLock.graceSeconds()) return;
                if (BiometricAppLock.enabled() && target > BiometricAppLock.graceSeconds()) {
                    BiometricAppLock.confirmSensitiveChange(act, () -> {
                        BiometricAppLock.setGraceSeconds(target);
                        h.refresh();
                    }, h::refresh);
                } else {
                    BiometricAppLock.setGraceSeconds(target);
                }
            }));
        addDivider(h, card);
        addSwitchRow(h, card, ChessI18n.t("Khiên Đa nhiệm & Chống chụp màn hình (FLAG_SECURE)", "Recents & Screenshot Shield (FLAG_SECURE)"),
            ChessI18n.t("Che mờ nội dung trong trình đa nhiệm và chặn chụp ảnh màn hình", "Blanks Recents thumbnail and blocks screen captures"),
            BiometricAppLock.recentsShieldEnabled(), on -> {
                if (!on && BiometricAppLock.enabled()) {
                    BiometricAppLock.confirmSensitiveChange(act, () -> {
                        BiometricAppLock.setRecentsShieldEnabled(false);
                        h.refresh();
                    }, h::refresh);
                } else {
                    BiometricAppLock.setRecentsShieldEnabled(on);
                }
            });
    }

    // ---- 9. Session Stats & Tilt Guard ----

    private static void renderStats(Host h) {
        Activity act = h.activity();
        StudioThemeEngine.Tokens t = h.tokens();
        addSection(h, ChessI18n.t("Thống kê ngoại tuyến 100%", "100% Offline Session Statistics"), t.accent, t.accentSecondary);

        int gap = StudioComponents.dp(act, 10);
        int mh = StudioComponents.dp(act, t.cardMarginH());
        LinearLayout kpi1 = new LinearLayout(act);
        kpi1.setOrientation(LinearLayout.HORIZONTAL);
        kpi1.addView(miniStatCard(act, t, SessionStats.formatDuration(SessionStats.todayMs()), ChessI18n.t("Hôm nay", "Today"), 0xFF10B981),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        kpi1.addView(new View(act), new LinearLayout.LayoutParams(gap, 1));
        kpi1.addView(miniStatCard(act, t, SessionStats.formatDuration(SessionStats.totalMs()), ChessI18n.t("Tổng tích lũy", "All-Time"), 0xFF3B82F6),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams k1Lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        k1Lp.setMargins(mh, StudioComponents.dp(act, 2), mh, 0);
        h.list().addView(kpi1, k1Lp);

        LinearLayout kpi2 = new LinearLayout(act);
        kpi2.setOrientation(LinearLayout.HORIZONTAL);
        kpi2.addView(miniStatCard(act, t, String.valueOf(SessionStats.gamesStarted()), ChessI18n.t("Phiên ván cờ", "Game Sessions"), 0xFF8B5CF6),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        kpi2.addView(new View(act), new LinearLayout.LayoutParams(gap, 1));
        kpi2.addView(miniStatCard(act, t, SessionStats.puzzleSessions() + " / " + SessionStats.reviewSessions(), ChessI18n.t("Bài tập / Xem lại", "Puzzles / Reviews"), 0xFFF59E0B),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams k2Lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        k2Lp.setMargins(mh, gap, mh, StudioComponents.dp(act, 6));
        h.list().addView(kpi2, k2Lp);

        LinearLayout card = addCard(h);
        card.addView(StudioComponents.sliderRow(act, t,
            ChessI18n.t("Nhắc nghỉ Tilt Guard (0 = tắt)", "Tilt-Guard Break Alert (0 = off)"),
            0, 120, SessionStats.tiltGuardMinutes(), "m", SessionStats::setTiltGuardMinutes, null));
        addDivider(h, card);
        card.addView(StudioComponents.sliderRow(act, t,
            ChessI18n.t("Cảnh báo chuỗi ván liên tục (0 = tắt)", "Continuous Games Alert (0 = off)"),
            0, 20, SessionStats.maxGamesStreak(), "", SessionStats::setMaxGamesStreak, null));
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Đặt lại thống kê cục bộ", "Reset Local Stats"),
            null, StudioIcons.IC_RESET, 0xFF64748B, 0xFF94A3B8, v -> {
                SessionStats.resetAllStats();
                Utils.toast(ChessI18n.t("Đã đặt lại thống kê", "Local stats cleared"));
                h.refresh();
            });

        addSection(h, ChessI18n.t("Nghỉ Hạ Hỏa tự nguyện (Chống cày tụt Elo)", "Voluntary Tilt Cooldown (Elo Protection)"), 0xFFF59E0B, 0xFFF43F5E);
        LinearLayout cdCard = addCard(h);
        long rem = SessionStats.cooldownRemainingMs();
        addInfoRow(h, cdCard, ChessI18n.t("Trạng thái hạ hỏa", "Cooldown Status"),
            rem > 0L
                ? ChessI18n.t("Còn ", "Active: ") + SessionStats.formatDuration(rem)
                : ChessI18n.t("Không hoạt động", "Inactive"));
        addDivider(h, cdCard);
        addButtonRow(h, cdCard, ChessI18n.t("Bật nghỉ hạ hỏa 15 phút", "Start 15-Minute Cooldown"),
            ChessI18n.t("Tạm nhắc nghỉ ngắn để giữ đầu óc tỉnh táo", "Short mindful pause to protect your Elo"),
            StudioIcons.IC_CLOCK, 0xFFF59E0B, 0xFFEA580C, v -> {
                SessionStats.startCooldownMinutes(15);
                Utils.toast(ChessI18n.t("Đã bật nhắc nghỉ hạ hỏa 15 phút", "15-minute voluntary cooldown started"));
                h.refresh();
            });
        addDivider(h, cdCard);
        addButtonRow(h, cdCard, ChessI18n.t("Bật nghỉ hạ hỏa 30 phút", "Start 30-Minute Cooldown"),
            null, StudioIcons.IC_CLOCK, 0xFFEC4899, 0xFFF43F5E, v -> {
                SessionStats.startCooldownMinutes(30);
                Utils.toast(ChessI18n.t("Đã bật nhắc nghỉ hạ hỏa 30 phút", "30-minute voluntary cooldown started"));
                h.refresh();
            });
        if (rem > 0L) {
            addDivider(h, cdCard);
            addButtonRow(h, cdCard, ChessI18n.t("Kết thúc nghỉ sớm (Tôi đã bình tĩnh)", "End Cooldown Early (I'm Calm)"),
                null, StudioIcons.IC_CHECK, 0xFF10B981, 0xFF06B6D4, v -> {
                    SessionStats.clearCooldown();
                    h.refresh();
                });
        }
    }

    private static View miniStatCard(Activity act, StudioThemeEngine.Tokens t, String val, String label, int accentCol) {
        int readable = t.isLight ? StudioThemeEngine.ensureLightBgContrast(accentCol) : accentCol;
        LinearLayout c = StudioComponents.card(act, t);
        c.setPadding(StudioComponents.dp(act, 14), StudioComponents.dp(act, 11),
            StudioComponents.dp(act, 14), StudioComponents.dp(act, 11));
        c.addView(StudioComponents.text(act, val, 19f, readable, true));
        TextView l = StudioComponents.text(act, label, 11.5f, t.textSecondary, false);
        l.setPadding(0, StudioComponents.dp(act, 2), 0, 0);
        c.addView(l);
        return c;
    }

    // ---- 10. Local Cosmetic Title ----

    private static void renderLocalTitle(Host h) {
        Activity act = h.activity();
        StudioThemeEngine.Tokens t = h.tokens();
        addSection(h, ChessI18n.t("Danh hiệu hiển thị cục bộ (Chỉ trên máy bạn)", "Local Cosmetic Title Flair (On-Device Only)"), t.accent, t.accentSecondary);
        LinearLayout card = addCard(h);
        addInfoRow(h, card, ChessI18n.t("Tên tài khoản áp dụng", "Target Username"),
            LocalCustomTitle.targetUsername().isEmpty() ? ChessI18n.t("Chưa đặt", "Not set") : LocalCustomTitle.targetUsername());
        addDivider(h, card);
        addInfoRow(h, card, ChessI18n.t("Danh hiệu hiện tại", "Selected Badge"), LocalCustomTitle.customBadge());
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Chỉnh sửa Tên tài khoản & Danh hiệu", "Edit Username & Badge"),
            ChessI18n.t("100% cục bộ trên máy, không gửi lên máy chủ", "100% on-device cosmetic flair"),
            StudioIcons.IC_CROWN, 0xFFF59E0B, 0xFFF43F5E, v -> {
                if (act.isFinishing() || act.isDestroyed()) return;
                LinearLayout box = new LinearLayout(act);
                box.setOrientation(LinearLayout.VERTICAL);
                EditText userIn = styledInput(act, t, ChessI18n.t("Tên đăng nhập Chess.com của bạn", "Your Chess.com username"),
                    LocalCustomTitle.targetUsername(), InputType.TYPE_CLASS_TEXT);
                EditText badgeIn = styledInput(act, t, "GM, IM, FM, X0R...", LocalCustomTitle.customBadge(), InputType.TYPE_CLASS_TEXT);
                box.addView(userIn, inputParams(act, 0, 10));
                box.addView(badgeIn, inputParams(act, 0, 14));
                Dialog[] holder = new Dialog[1];
                TextView save = StudioComponents.primaryButton(act, t, ChessI18n.t("Lưu danh hiệu", "Save Badge"), b -> {
                    String u = userIn.getText().toString().trim();
                    LocalCustomTitle.setTargetUsername(u);
                    LocalCustomTitle.setCustomBadge(badgeIn.getText().toString());
                    if (!u.isEmpty()) Features.setEnabled(Features.LOCAL_CUSTOM_TITLE, true);
                    if (holder[0] != null) holder[0].dismiss();
                    h.restartNeeded();
                });
                box.addView(save, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                Dialog dlg = StudioComponents.createBottomSheet(act, t, ChessI18n.t("Danh hiệu cục bộ", "Local Title Flair"), null, box);
                if (dlg == null) return;
                holder[0] = dlg;
                dlg.show();
            });

        addSection(h, ChessI18n.t("Chọn nhanh danh hiệu phổ biến", "Quick Badge Presets"), t.accent, t.accentSecondary);
        LinearLayout presetCard = addCard(h);
        String currentBadge = LocalCustomTitle.customBadge();
        for (int i = 0; i < LocalCustomTitle.PRESETS.length; i++) {
            String preset = LocalCustomTitle.PRESETS[i];
            if (i > 0) addDivider(h, presetCard);
            boolean chosen = preset.equals(currentBadge);
            addCycleRow(h, presetCard, preset,
                chosen ? ChessI18n.t("Đang chọn", "Selected") : ChessI18n.t("Áp dụng", "Apply"), () -> {
                    LocalCustomTitle.setCustomBadge(preset);
                    if (!LocalCustomTitle.targetUsername().isEmpty()) {
                        Features.setEnabled(Features.LOCAL_CUSTOM_TITLE, true);
                    }
                    h.restartNeeded();
                });
        }
    }

    // ---- 11. Cache & Storage Manager ----

    private static void renderCache(Host h) {
        Activity act = h.activity();
        StudioThemeEngine.Tokens t = h.tokens();
        CacheManager.StorageSummary sum = CacheManager.inspect(act);
        addSection(h, ChessI18n.t("Dung lượng ngoại tuyến", "Offline Storage Breakdown"), t.accent, t.accentSecondary);
        LinearLayout card = addCard(h);
        addInfoRow(h, card, ChessI18n.t("Bộ nhớ đệm ứng dụng", "App Cache"), CacheManager.formatBytes(sum.appCacheBytes + sum.externalCacheBytes));
        addDivider(h, card);
        addInfoRow(h, card, ChessI18n.t("Dữ liệu Bài tập Lichess", "Lichess Puzzles DB"), CacheManager.formatBytes(sum.lichessPuzzlesBytes));
        addDivider(h, card);
        addInfoRow(h, card, ChessI18n.t("Phân tích đã lưu", "Saved Reviews"), CacheManager.formatBytes(sum.savedReviewsBytes));
        addDivider(h, card);
        addInfoRow(h, card, ChessI18n.t("Nhật ký chẩn đoán", "Diagnostic Logs"), CacheManager.formatBytes(sum.logsBytes));

        addSection(h, ChessI18n.t("Dọn dẹp an toàn", "Safe Cleanup Actions"), t.accent, t.accentSecondary);
        LinearLayout actCard = addCard(h);
        addButtonRow(h, actCard, ChessI18n.t("Dọn bộ nhớ đệm (An toàn)", "Clear App Cache (Safe)"),
            ChessI18n.t("Không mất đăng nhập hay cài đặt", "Preserves login session and settings"),
            StudioIcons.IC_BROOM, 0xFF10B981, 0xFF06B6D4, v -> {
                long freed = CacheManager.clearAppCache(act);
                Utils.toast(ChessI18n.t("Đã giải phóng ", "Freed ") + CacheManager.formatBytes(freed));
                h.refresh();
            });
        addDivider(h, actCard);
        addButtonRow(h, actCard, ChessI18n.t("Xóa nhật ký cục bộ", "Clear Local Logs"),
            null, StudioIcons.IC_INFO, 0xFF3B82F6, 0xFF6366F1, v -> {
                long freed = CacheManager.clearLogs(act);
                Utils.toast(ChessI18n.t("Đã xóa ", "Cleared ") + CacheManager.formatBytes(freed));
                h.refresh();
            });
        if (sum.savedReviewsBytes > 0) {
            addDivider(h, actCard);
            addButtonRow(h, actCard, ChessI18n.t("Xóa các phân tích ván đã lưu", "Clear Saved Game Reviews"),
                null, StudioIcons.IC_BROOM, 0xFFF59E0B, 0xFFEA580C, v -> {
                    long freed = CacheManager.clearSavedReviews(act);
                    Utils.toast(ChessI18n.t("Đã xóa ", "Cleared ") + CacheManager.formatBytes(freed));
                    h.refresh();
                });
        }
        if (Features.lichessPuzzlesPatched() && sum.lichessPuzzlesBytes > 64 * 1024L) {
            addDivider(h, actCard);
            addButtonRow(h, actCard, ChessI18n.t("Xóa kho bài tập Lichess ngoại tuyến", "Delete Offline Lichess Puzzles DB"),
                ChessI18n.t("Điểm Elo Glicko-2 của bạn vẫn được giữ nguyên", "Your local Glicko-2 puzzle rating stays intact"),
                StudioIcons.IC_BROOM, 0xFFEC4899, 0xFFF43F5E, v -> {
                    if (LichessPuzzles.deleting() || LichessPuzzles.downloadProgress() != null) {
                        Utils.toast(ChessI18n.t("Kho bài tập đang bận, thử lại sau giây lát...", "Puzzle database is busy, please wait..."));
                        return;
                    }
                    LichessPuzzles.deletePuzzles(() -> {
                        if (!act.isFinishing() && !act.isDestroyed()) h.refresh();
                    });
                    Utils.toast(ChessI18n.t("Đang xóa kho bài tập Lichess...", "Deleting offline Lichess puzzles..."));
                    h.refresh();
                });
        }
    }

    // ---- 12. Backup & Diagnostics ----

    private static void renderBackup(Host h) {
        Activity act = h.activity();
        StudioThemeEngine.Tokens t = h.tokens();
        addSection(h, ChessI18n.t("Sao lưu JSON & Chẩn đoán hệ thống", "JSON Backup & Live Diagnostics"), t.accent, t.accentSecondary);
        LinearLayout card = addCard(h);
        addInfoRow(h, card, ChessI18n.t("Bản vá hoạt động", "Active Patches"),
            Features.enabledCount() + " / " + Features.patchedCount());
        addDivider(h, card);
        addInfoRow(h, card, ChessI18n.t("Sự kiện Telemetry đã chặn", "Telemetry Events Blocked"),
            String.valueOf(TelemetryBlocker.blockedCount()));
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Xuất JSON cài đặt ra Clipboard (Tự lọc bí mật)", "Export Settings JSON to Clipboard (Secret-Safe)"),
            ChessI18n.t("Bao gồm cả giao diện Studio v2 · Không bao giờ xuất PIN/Token/Cookie", "Includes Studio v2 theme · Never exports PINs/Tokens/Cookies"),
            StudioIcons.IC_BACKUP, 0xFF10B981, 0xFF06B6D4, v -> {
                try {
                    String json = BackupManager.exportJson();
                    ClipboardManager cm = (ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);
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
        addButtonRow(h, card, ChessI18n.t("Khôi phục JSON từ Clipboard", "Import Settings JSON from Clipboard"),
            ChessI18n.t("Kiểm định kiểu dữ liệu nghiêm ngặt theo danh sách trắng", "Strict positive-allowlist & primitive type validation"),
            StudioIcons.IC_SHARE, 0xFF3B82F6, 0xFF8B5CF6, v -> {
                ClipboardManager cm = (ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = cm == null ? null : cm.getPrimaryClip();
                if (clip == null || clip.getItemCount() == 0) {
                    Utils.toast(ChessI18n.t("Clipboard trống", "Clipboard is empty"));
                    return;
                }
                CharSequence txt = clip.getItemAt(0).coerceToText(act);
                if (txt == null || txt.length() == 0) {
                    Utils.toast(ChessI18n.t("Clipboard trống", "Clipboard is empty"));
                    return;
                }
                try {
                    int count = BackupManager.importJson(txt.toString());
                    Utils.toast(ChessI18n.t("Đã khôi phục " + count + " cài đặt!", "Restored " + count + " settings!"));
                    h.restartNeeded();
                } catch (Throwable ex) {
                    Utils.toast(ChessI18n.t("JSON không hợp lệ", "Invalid JSON backup"));
                }
            });
        if (Features.logsPatched()) {
            addDivider(h, card);
            addButtonRow(h, card, ChessI18n.t("Xem nhật ký ứng dụng (App Logs)", "Open Diagnostic App Logs"),
                null, StudioIcons.IC_INFO, 0xFF8B5CF6, 0xFFEC4899, v ->
                    act.startActivity(new Intent(act, LogsActivity.class)));
        }
        addDivider(h, card);
        addButtonRow(h, card, ChessI18n.t("Đặt lại mặc định an toàn", "Reset All Settings to Defaults"),
            ChessI18n.t("Khôi phục cài đặt mặc định, giữ nguyên khóa bảo mật PIN", "Resets allowlisted settings while keeping App Lock PIN intact"),
            StudioIcons.IC_RESET, 0xFFEC4899, 0xFFF43F5E, v -> {
                BackupManager.resetSafeDefaults();
                Utils.toast(ChessI18n.t("Đã đặt lại mặc định", "Reset to safe defaults"));
                h.restartNeeded();
            });
    }

    // ---- Unified Royal Atelier Helpers ----

    private static void addSection(Host h, String title, int c1, int c2) {
        h.list().addView(StudioComponents.sectionHeader(h.activity(), h.tokens(), title, c1, c2, null));
    }

    private static void addCaption(Host h, String text) {
        h.list().addView(StudioComponents.caption(h.activity(), h.tokens(), text));
    }

    private static LinearLayout addCard(Host h) {
        LinearLayout card = StudioComponents.card(h.activity(), h.tokens());
        h.list().addView(card, StudioComponents.cardParams(h.activity(), h.tokens(), 4));
        return card;
    }

    private static void addDivider(Host h, LinearLayout card) {
        card.addView(StudioComponents.divider(h.activity(), h.tokens(), 16));
    }

    private static LinearLayout makeRow(Context ctx, StudioThemeEngine.Tokens t) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(StudioComponents.dp(ctx, 16), StudioComponents.dp(ctx, t.rowPadV()),
            StudioComponents.dp(ctx, 16), StudioComponents.dp(ctx, t.rowPadV()));
        return row;
    }

    private static void addInfoRow(Host h, LinearLayout card, String label, String value) {
        Activity act = h.activity();
        StudioThemeEngine.Tokens t = h.tokens();
        LinearLayout row = makeRow(act, t);
        row.addView(StudioComponents.text(act, label, 14.5f, t.textPrimary, false),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(StudioComponents.badgePill(act, value, t.cardElevated, t.accent));
        card.addView(row);
    }

    private static void addCycleRow(Host h, LinearLayout card, String label, String valuePill, Runnable onClick) {
        Activity act = h.activity();
        StudioThemeEngine.Tokens t = h.tokens();
        LinearLayout row = makeRow(act, t);
        row.setBackground(StudioComponents.rowRipple(t));
        row.addView(StudioComponents.text(act, label, 14.5f, t.textPrimary, true),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView pill = StudioComponents.badgePill(act, valuePill, t.accentContainer, t.accent);
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pLp.setMarginStart(StudioComponents.dp(act, 8));
        row.addView(pill, pLp);
        row.setOnClickListener(v -> {
            StudioComponents.hapticTap(v, t);
            onClick.run();
        });
        card.addView(row);
    }

    private static void addButtonRow(
        Host h, LinearLayout card, String title, String subtitle,
        int iconId, int c1, int c2, View.OnClickListener click
    ) {
        Activity act = h.activity();
        StudioThemeEngine.Tokens t = h.tokens();
        LinearLayout row = makeRow(act, t);
        row.setBackground(StudioComponents.rowRipple(t));

        FrameLayout badge = StudioComponents.iconBadge(act, t,
            StudioIcons.create(iconId, Color.WHITE), c1, c2, 36);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(StudioComponents.dp(act, 36), StudioComponents.dp(act, 36));
        bLp.setMarginEnd(StudioComponents.dp(act, 12));
        row.addView(badge, bLp);

        LinearLayout texts = new LinearLayout(act);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(StudioComponents.text(act, title, 14.5f, t.textPrimary, true));
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = StudioComponents.text(act, subtitle, 12f, t.textSecondary, false);
            sub.setPadding(0, StudioComponents.dp(act, 2), 0, 0);
            texts.addView(sub);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView chev = new ImageView(act);
        chev.setImageDrawable(StudioIcons.create(StudioIcons.IC_CHEVRON_RIGHT, t.textMuted));
        row.addView(chev, new LinearLayout.LayoutParams(StudioComponents.dp(act, 18), StudioComponents.dp(act, 18)));
        row.setOnClickListener(v -> {
            StudioComponents.hapticTap(v, t);
            click.onClick(v);
        });
        card.addView(row);
    }

    private static void addSwitchRow(
        Host h, LinearLayout card, String label, String subtitle,
        boolean initial, StudioComponents.OnToggle onToggle
    ) {
        Activity act = h.activity();
        StudioThemeEngine.Tokens t = h.tokens();
        LinearLayout row = makeRow(act, t);
        row.setBackground(StudioComponents.rowRipple(t));

        LinearLayout texts = new LinearLayout(act);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(StudioComponents.text(act, label, 14.5f, t.textPrimary, true));
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = StudioComponents.text(act, subtitle, 12f, t.textSecondary, false);
            sub.setPadding(0, StudioComponents.dp(act, 2), 0, 0);
            texts.addView(sub);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        StudioComponents.StudioSwitch sw = new StudioComponents.StudioSwitch(act, t, initial, onToggle);
        sw.setContentDescription(label);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.setMarginStart(StudioComponents.dp(act, 12));
        row.addView(sw, sLp);
        row.setOnClickListener(v -> sw.toggle());
        card.addView(row);
    }

    private static void renderStudyVault(Host h) {
        Activity act = h.activity();
        StudioThemeEngine.Tokens t = h.tokens();
        List<FenStudyVault.Entry> entries = FenStudyVault.loadAll(act);

        addSection(h, ChessI18n.t("Kho thế cờ hậu-ván (" + entries.size() + "/" + FenStudyVault.MAX_ENTRIES + ")",
            "Post-Game Study Bookmarks (" + entries.size() + "/" + FenStudyVault.MAX_ENTRIES + ")"), t.accent, t.accentSecondary);
        LinearLayout ctrlCard = addCard(h);
        addButtonRow(h, ctrlCard,
            ChessI18n.t("Xuất toàn bộ PGN Study Pack", "Export All as PGN Study Pack"),
            ChessI18n.t("Sao chép toàn bộ thế cờ & ghi chú vào bộ nhớ tạm", "Copies all saved FENs and notes as a multi-game PGN study pack"),
            StudioIcons.IC_BACKUP, 0xFF38BDF8, 0xFF6366F1,
            v -> FenStudyVault.copyVaultStudyPack(act));
        if (Features.localPgnNotesVaultPatched()) {
            addDivider(h, ctrlCard);
            addButtonRow(h, ctrlCard,
                ChessI18n.t("Kho ghi chú PGN hậu-ván (Wave V)", "Post-Game PGN Study Notes Vault"),
                ChessI18n.t("Xem, quản lý và xuất ghi chú PGN ngoại tuyến (bị khóa tuyệt đối khi đang thi đấu)",
                    "Inspect, manage, and export offline post-game PGN study notes (fail-closed during live matches)"),
                StudioIcons.IC_BOARD, 0xFF10B981, 0xFF06B6D4,
                v -> ChessWaveVStudio.openPgnStudyVaultDialog(act));
        }
        if (!entries.isEmpty()) {
            addDivider(h, ctrlCard);
            addButtonRow(h, ctrlCard,
                ChessI18n.t("Xóa sạch Kho thế cờ", "Clear All Saved Bookmarks"),
                ChessI18n.t("Xóa toàn bộ " + entries.size() + " vị trí đã lưu cục bộ", "Deletes all " + entries.size() + " locally stored study bookmarks"),
                StudioIcons.IC_BROOM, 0xFFEF4444, 0xFFF97316,
                v -> new android.app.AlertDialog.Builder(act)
                    .setTitle(ChessI18n.t("Xóa Kho thế cờ?", "Clear Study Vault?"))
                    .setMessage(ChessI18n.t("Thao tác này sẽ xóa toàn bộ các thế cờ đã lưu trên máy.", "This removes all locally bookmarked FEN positions."))
                    .setPositiveButton(ChessI18n.t("Xóa", "Clear"), (d, w) -> {
                        FenStudyVault.clearAll(act);
                        h.refresh();
                    })
                    .setNegativeButton(ChessI18n.t("Hủy", "Cancel"), null)
                    .show());
        }

        if (entries.isEmpty()) {
            LinearLayout emptyCard = addCard(h);
            TextView msg = StudioComponents.text(act,
                ChessI18n.t("Chưa có thế cờ nào. Mở một ván đã kết thúc hoặc màn hình Phân tích rồi bấm \"★ Save\" trên thanh nổi.",
                    "No bookmarks yet. Open any finished game or Analysis board and tap \"★ Save\" on the post-game pill."),
                13.5f, t.textSecondary, false);
            msg.setPadding(StudioComponents.dp(act, 16), StudioComponents.dp(act, 16),
                StudioComponents.dp(act, 16), StudioComponents.dp(act, 16));
            emptyCard.addView(msg);
            return;
        }

        LinearLayout listCard = addCard(h);
        for (int i = 0; i < entries.size(); i++) {
            final FenStudyVault.Entry entry = entries.get(i);
            if (i > 0) addDivider(h, listCard);
            String title = !entry.eco.isEmpty()
                ? (entry.eco + (entry.openingName.isEmpty() ? "" : " · " + entry.openingName))
                : ChessI18n.t("Thế cờ #" + (i + 1), "Position #" + (i + 1));
            String sub = (!entry.note.isEmpty() ? entry.note + "\n" : "") + entry.fen;
            addButtonRow(h, listCard, title, sub, StudioIcons.IC_BOARD, t.accent, t.accentSecondary, v -> {
                String[] actions = {
                    ChessI18n.t("Sao chép FEN", "Copy FEN"),
                    ChessI18n.t("Mở phân tích trên Lichess ↗", "Open on Lichess Analysis ↗"),
                    ChessI18n.t("Sửa ghi chú", "Edit Study Note"),
                    ChessI18n.t("Xóa thế cờ này", "Delete Bookmark")
                };
                new android.app.AlertDialog.Builder(act)
                    .setTitle(title)
                    .setItems(actions, (d, which) -> {
                        if (which == 0) {
                            FenStudyVault.copyEntryFen(act, entry);
                        } else if (which == 1) {
                            FenStudyVault.openInLichess(act, entry);
                        } else if (which == 2) {
                            EditText et = styledInput(act, t, ChessI18n.t("Ghi chú bài học...", "Study note..."), entry.note, InputType.TYPE_CLASS_TEXT);
                            new android.app.AlertDialog.Builder(act)
                                .setTitle(ChessI18n.t("Sửa ghi chú", "Edit Study Note"))
                                .setView(et)
                                .setPositiveButton(ChessI18n.t("Lưu", "Save"), (d2, w2) -> {
                                    FenStudyVault.updateNote(act, entry, et.getText() == null ? "" : et.getText().toString());
                                    h.refresh();
                                })
                                .setNegativeButton(ChessI18n.t("Hủy", "Cancel"), null)
                                .show();
                        } else if (which == 3) {
                            FenStudyVault.deletePosition(act, entry.key);
                            h.refresh();
                        }
                    }).show();
            });
        }
    }

    private static EditText styledInput(Context ctx, StudioThemeEngine.Tokens t, String hint, String value, int inputType) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setText(value);
        et.setInputType(inputType);
        et.setSingleLine(true);
        et.setTextColor(t.textPrimary);
        et.setHintTextColor(t.textMuted);
        et.setTextSize(14.5f);
        et.setPadding(StudioComponents.dp(ctx, 14), StudioComponents.dp(ctx, 11),
            StudioComponents.dp(ctx, 14), StudioComponents.dp(ctx, 11));
        et.setBackground(StudioComponents.roundedRect(
            t.cardElevated, StudioComponents.dp(ctx, 12), Math.max(1, StudioComponents.dp(ctx, 1)), t.border));
        return et;
    }

    private static LinearLayout.LayoutParams inputParams(Context ctx, int topDp, int bottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = StudioComponents.dp(ctx, topDp);
        lp.bottomMargin = StudioComponents.dp(ctx, bottomDp);
        return lp;
    }
}
