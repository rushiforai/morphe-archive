// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutSettingsDialog.java
// Java / Android API 26+ / Aurora X0R v3.5 Cyan-Obsidian Studio Control Hub for CapCut X0R (96 languages + 9 RTL)

package app.zaxor.extension.capcut;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.aurora.AuroraAboutDialog;
import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

@SuppressWarnings("unused")
public final class CapCutSettingsDialog extends Dialog {
    private static final int ACCENT_CYAN = Color.parseColor("#00E5FF");
    private static final int ACCENT_RECORD = Color.parseColor("#FF2E63");
    private static final int ACCENT_AMBER = Color.parseColor("#FFD166");

    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "CapCutSettingsIO");
        t.setDaemon(true);
        return t;
    });

    private final Activity host;
    private volatile CapCutDraftManager.StorageReport cachedStorageReport;
    private volatile boolean storageScanRequested = false;
    private AuroraConfig auroraConfig;
    private AuroraTokens.AuroraPalette aurora;
    private LinearLayout rootContainer;
    private LinearLayout heroHolder;
    private FrameLayout chipStripHolder;
    private LinearLayout featureListContainer;

    private String searchQuery = "";
    private String activeFilter = "ALL";

    public CapCutSettingsDialog(Activity activity) {
        super(activity, android.R.style.Theme_Material_NoActionBar);
        this.host = activity;
    }

    public static AuroraTokens.BrandSpec capcutBrandSpec(Activity host) {
        return new AuroraTokens.BrandSpec(
                "CapCut X0R",
                "Next-Gen Studio, Drafts & Privacy Suite",
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(host),
                ACCENT_CYAN,
                ACCENT_RECORD,
                ACCENT_AMBER,
                "https://github.com/k4z3x0r/kazexor-patches",
                new String[] {
                        "Aurora X0R v4.0 Engine (Follow System, 96 Languages, 9 RTL, Support Center Export & Crash Recovery)",
                        "81 policy-clean non-root patches for CapCut 20.5.0: Signing Fix (#23/#25), Filters/Effects WAF Fix (#24), Clone Deeplink Scope, Wave V Editor Studio (Precision Scrub, Compact Density, Speed Presets, A-B Loop, Colorblind Palette, WCAG AAA Timeline, Keyboard/Stylus Bridge, Duplicate Detector, Bitrate Calculator, OOM Shield & Checkpoints), Draft Health, Safe Cleaner, Audio Guard & Privacy",
                        "Honest Licensing Boundary: paid Pro/Ultra tiers, paid templates/4K exports, watermarks, and Play Billing remain intact",
                        "GPL-3.0 credits: kveld9/kveld-extra-morphe-patches & durgesh0505/chiggi_morphe_patches"
                }
        );
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, capcutBrandSpec(host));
        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(aurora.bgTop));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
            CapCutAppLock.secureDialog(this);
        }
        rootContainer = new LinearLayout(host);
        rootContainer.setOrientation(LinearLayout.VERTICAL);
        AuroraMotion.applySafeSystemBarInsets(rootContainer, 0, 0, 0, 680);
        setContentView(rootContainer);
        rebuildUi();
        AuroraComponents.attachLiveSystemThemeObserver(host, this, () -> {
            if (AuroraConfig.load(host).isFollowSystem()) {
                rebuildUi();
            }
        });
    }

    public void rebuildUi() {
        if (rootContainer == null) return;
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, capcutBrandSpec(host));
        AuroraComponents.registerSecureHost(host,
                CapCutAppLock.isLockEnabled() || CapCutSettings.isFeatureToggledOn(CapCutPatchFeature.PRIVACY_RECENTS_SHIELD));
        Window w = getWindow();
        if (w != null) {
            AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
            CapCutAppLock.secureDialog(this);
        }
        if (AuroraConfig.hasLanguageModeStored(host)) {
            String globalLang = AuroraConfig.getLanguageMode(host);
            if (!globalLang.equals(CapCutSettings.getLanguage())) {
                CapCutSettings.setLanguage(globalLang);
            }
        }
        AuroraI18n.applyLayoutDirection(rootContainer,
                AuroraI18n.resolveForAurora(host, CapCutI18n.isVietnamese()));
        rootContainer.setBackground(AuroraGraphics.makeCanvasBackground(aurora));
        rootContainer.removeAllViews();

        ScrollView scroll = new ScrollView(host);
        scroll.setFillViewport(true);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        LinearLayout body = new LinearLayout(host);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(14);
        body.setPadding(pad, dp(10), pad, dp(28));
        scroll.addView(body, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        heroHolder = new LinearLayout(host);
        heroHolder.setOrientation(LinearLayout.VERTICAL);
        rebuildHeroDashboard();
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.bottomMargin = dp(10);
        body.addView(heroHolder, hlp);

        if (CapCutLogger.isSafeModeActive()) {
            body.addView(buildSafeModeBanner());
        }
        if (CapCutLogger.isDraftRecoveryNoticePending()) {
            body.addView(buildDraftRecoveryBanner());
        }

        body.addView(buildMasterPauseCard());
        body.addView(AuroraComponents.makeSectionHeading(host, aurora,
                CapCutI18n.t("Creator Studios & Tools", "Công cụ Dựng phim & Tiện ích")));
        body.addView(buildQuickStudiosGrid());

        body.addView(AuroraComponents.makeSearchBar(host, aurora,
                CapCutI18n.t("Search CapCut X0R features...", "Tìm tính năng CapCut X0R..."),
                searchQuery, new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                        searchQuery = s == null ? "" : s.toString();
                        renderFeatureList();
                    }
                    @Override public void afterTextChanged(Editable s) { }
                }));

        chipStripHolder = new FrameLayout(host);
        refreshCategoryChips();
        body.addView(chipStripHolder, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        featureListContainer = new LinearLayout(host);
        featureListContainer.setOrientation(LinearLayout.VERTICAL);
        body.addView(featureListContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        renderFeatureList();

        rootContainer.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        CapCutWindowController.applyNightDimmerToDialog(host, this);
    }

    private void rebuildHeroDashboard() {
        if (heroHolder == null) return;
        heroHolder.removeAllViews();
        View hero = AuroraHubChrome.buildHeroDashboard(
                host, capcutBrandSpec(host), auroraConfig, aurora,
                CapCutSettings.getActiveFeatureCount(), CapCutSettings.getAppliedCount(),
                CapCutI18n.isVietnamese(), this::rebuildUi, this::dismiss);
        heroHolder.addView(hero, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private View buildSafeModeBanner() {
        LinearLayout card = makeCard(aurora.danger);
        TextView msg = new TextView(host);
        msg.setText(CapCutI18n.t(
                "CrashGuard Safe Mode is active after repeated crashes. Optional hooks are paused.",
                "Chế độ An toàn CrashGuard đang bật sau nhiều lần văng app. Các hook phụ đang tạm dừng."));
        msg.setTextColor(aurora.textPrimary);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        card.addView(msg);
        TextView btn = AuroraComponents.makeButton(host, aurora,
                CapCutI18n.t("Exit Safe Mode", "Thoát Chế độ An toàn"), 2, v -> {
                    CapCutLogger.clearSafeMode();
                    rebuildUi();
                });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        card.addView(btn, lp);
        return card;
    }

    private View buildDraftRecoveryBanner() {
        LinearLayout card = makeCard(aurora.warning);
        TextView msg = new TextView(host);
        msg.setText(CapCutI18n.t(
                "Previous editing session ended unexpectedly. Inspect local drafts or export a metadata backup.",
                "Phiên dựng phim trước bị gián đoạn đột ngột. Kiểm tra thư mục dự án hoặc sao lưu metadata ngay."));
        msg.setTextColor(aurora.textPrimary);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        card.addView(msg);
        TextView btn = AuroraComponents.makeButton(host, aurora,
                CapCutI18n.t("Dismiss Notice", "Đã hiểu"), 1, v -> {
                    CapCutLogger.clearDraftRecoveryNotice();
                    rebuildUi();
                });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        card.addView(btn, lp);
        return card;
    }

    private View buildMasterPauseCard() {
        LinearLayout card = makeCard(0);
        card.addView(AuroraComponents.makeSwitchRow(host, aurora,
                CapCutI18n.t("Master Pause (Restore stock behavior)", "Tạm dừng toàn bộ (Chạy như CapCut gốc)"),
                CapCutI18n.t("Temporarily pause optional hooks without losing toggles. App Lock stays active.",
                        "Tạm tắt các hook tùy chỉnh mà không mất thiết lập. Khóa ứng dụng vẫn hoạt động."),
                CapCutSettings.isMasterPaused(),
                (sw, checked) -> {
                    CapCutSettings.setMasterPaused(checked);
                    rebuildHeroDashboard();
                    CapCutRuntime.refreshActiveWindow();
                }));
        return card;
    }

    private View buildQuickStudiosGrid() {
        LinearLayout grid = new LinearLayout(host);
        grid.setOrientation(LinearLayout.VERTICAL);

        CapCutDraftManager.StorageReport st = cachedStorageReport;
        if (st == null && !storageScanRequested) {
            storageScanRequested = true;
            final Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
            IO_EXEC.execute(() -> {
                CapCutDraftManager.StorageReport rep = CapCutDraftManager.inspectStorage(appCtx);
                cachedStorageReport = rep;
                host.runOnUiThread(() -> {
                    if (!host.isFinishing() && !host.isDestroyed() && isShowing()) {
                        rebuildUi();
                    }
                });
            });
        }
        String draftsVal = st != null
                ? (st.draftCount + " • " + CapCutDraftManager.formatBytes(st.draftsBytes))
                : CapCutI18n.t("Scanning...", "Đang quét...");
        String cacheVal = st != null
                ? CapCutDraftManager.formatBytes(st.cacheBytes)
                : CapCutI18n.t("Scanning...", "Đang quét...");
        String[][] items = {
                { "drafts", CapCutI18n.t("Draft Inspector", "Soi Dự án nháp"), draftsVal },
                { "notes", CapCutI18n.t("Script & Shot Vault", "Sổ kịch bản & Timecode"),
                        CapCutNotesVault.getNotes().size() + CapCutI18n.t(" notes offline", " ghi chú cục bộ") },
                { "cleaner", CapCutI18n.t("Safe Cache Cleaner", "Dọn Cache an toàn"), cacheVal },
                { "backup_drafts", CapCutI18n.t("Backup Draft Meta", "Sao lưu Meta dự án"),
                        CapCutI18n.t("ZIP export (Projects safe)", "Xuất ZIP an toàn") },
                { "profiles", CapCutI18n.t("Quick Profiles", "Hồ sơ nhanh"),
                        CapCutI18n.t("Creator / Privacy / Battery", "Dựng phim / Bảo mật / Pin") },
                { "display", CapCutI18n.t("Dimmer & Safe Grid", "Lọc đêm & Lưới 9:16"),
                        CapCutSettings.getDimmerLevel() + "% • " + gridLabel(CapCutSettings.getGridStyle()) },
                { "audio", CapCutI18n.t("Audio Monitor", "Giám sát Âm thanh"),
                        "Ear " + CapCutSettings.getEarSafePct() + "% • +" + CapCutSettings.getLoudnessMb() + "mB" },
                { "wavev", CapCutI18n.t("Wave V Studio", "Phòng dựng Wave V"),
                        CapCutWaveVEngine.formatSpeedLabel(CapCutWaveVEngine.getPreviewSpeed())
                                + " • " + CapCutSettings.getScrubMultiplierPct() + "% scrub" },
                { "applock", CapCutI18n.t("App Lock & PIN", "Khóa & Mã PIN"),
                        CapCutAppLock.hasPinConfigured()
                                ? CapCutI18n.t("PIN configured", "Đã đặt PIN")
                                : CapCutI18n.t("Biometric / PIN", "Vân tay / PIN") },
                { "diag", CapCutI18n.t("Hook Diagnostics", "Chẩn đoán Hook"),
                        CapCutLogger.totalHookHits() + CapCutI18n.t(" live hits", " lượt chạy") },
                { "json", CapCutI18n.t("Settings Backup", "Sao lưu Cài đặt JSON"),
                        CapCutI18n.t("Export / Import", "Xuất / Nhập") },
                { "about", CapCutI18n.t("About & GPL", "Thông tin & GPL"),
                        "v" + BuildConfig.BUNDLE_VERSION }
        };

        for (int r = 0; r < items.length; r += 2) {
            LinearLayout row = new LinearLayout(host);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 2 && (r + c) < items.length; c++) {
                final String id = items[r + c][0];
                LinearLayout tile = AuroraComponents.makeBentoTile(
                        host, aurora, AuroraGraphics.Icon.SPARKLE, aurora.jewel(r + c),
                        items[r + c][2], items[r + c][1], null, v -> onStudioTileClicked(id));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c == 0 && (r + 1) < items.length) lp.setMarginEnd(dp(8));
                row.addView(tile, lp);
            }
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = dp(8);
            grid.addView(row, rlp);
        }
        return grid;
    }

    private void onStudioTileClicked(String id) {
        switch (id) {
            case "drafts": showDraftsModal(); break;
            case "notes": showNotesModal(); break;
            case "cleaner": showCleanerModal(); break;
            case "backup_drafts": {
                final Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
                IO_EXEC.execute(() -> {
                    File zip = CapCutDraftManager.exportDraftMetadataBackupZip(appCtx);
                    host.runOnUiThread(() -> {
                        if (!host.isFinishing() && !host.isDestroyed()) {
                            Toast.makeText(host, zip != null
                                    ? CapCutI18n.t("Saved: " + zip.getName(), "Đã lưu: " + zip.getName())
                                    : CapCutI18n.t("Backup failed", "Sao lưu thất bại"), Toast.LENGTH_LONG).show();
                        }
                    });
                });
                break;
            }
            case "profiles": showProfilesModal(); break;
            case "display": showDisplayModal(); break;
            case "audio": showAudioModal(); break;
            case "wavev": showWaveVStudioModal(); break;
            case "applock": showAppLockModal(); break;
            case "diag": showDiagnosticsModal(); break;
            case "json": showJsonBackupModal(); break;
            case "about":
                AuroraAboutDialog.show(host, capcutBrandSpec(host),
                        CapCutSettings.getActiveFeatureCount(), CapCutSettings.getAppliedCount(),
                        CapCutI18n.isVietnamese());
                break;
            default: break;
        }
    }

    private void refreshCategoryChips() {
        chipStripHolder.removeAllViews();
        HorizontalScrollView hsv = new HorizontalScrollView(host);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setPadding(0, dp(8), 0, dp(8));
        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);

        String[][] base = {
                { "ALL", CapCutI18n.t("All", "Tất cả") },
                { "ACTIVE", CapCutI18n.t("Active", "Đang bật") },
                { "INACTIVE", CapCutI18n.t("Inactive", "Đang tắt") },
                { "FAVORITES", CapCutI18n.t("★ Favorites", "★ Yêu thích") },
                { "RECENTS", CapCutI18n.t("◷ Recent", "◷ Gần đây") }
        };
        for (String[] pair : base) {
            addFilterChip(row, pair[0], pair[1]);
        }
        for (CapCutPatchFeature.Section s : CapCutPatchFeature.Section.values()) {
            addFilterChip(row, s.name(), CapCutI18n.t(s.titleEn, s.titleVi));
        }
        hsv.addView(row);
        chipStripHolder.addView(hsv);
    }

    private void addFilterChip(LinearLayout row, String key, String label) {
        TextView chip = AuroraComponents.makeChip(host, aurora, label, activeFilter.equals(key), aurora.accent, v -> {
            activeFilter = key;
            refreshCategoryChips();
            renderFeatureList();
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(6));
        row.addView(chip, lp);
    }

    private void renderFeatureList() {
        featureListContainer.removeAllViews();
        String q = AuroraI18n.foldForSearch(searchQuery);
        Set<String> favs = AuroraConfig.getFavorites(host);
        List<String> recents = AuroraConfig.getRecents(host);
        int shown = 0;

        for (CapCutPatchFeature.Section sec : CapCutPatchFeature.Section.values()) {
            LinearLayout secBox = new LinearLayout(host);
            secBox.setOrientation(LinearLayout.VERTICAL);
            int secCount = 0;

            for (CapCutPatchFeature f : CapCutPatchFeature.values()) {
                if (f.section != sec) continue;
                boolean active = CapCutSettings.isFeatureActive(f);
                if ("ACTIVE".equals(activeFilter) && !active) continue;
                if ("INACTIVE".equals(activeFilter) && active) continue;
                if ("FAVORITES".equals(activeFilter) && !favs.contains(f.id)) continue;
                if ("RECENTS".equals(activeFilter) && !recents.contains(f.id)) continue;
                if (!"ALL".equals(activeFilter) && !"ACTIVE".equals(activeFilter)
                        && !"INACTIVE".equals(activeFilter) && !"FAVORITES".equals(activeFilter)
                        && !"RECENTS".equals(activeFilter) && !sec.name().equals(activeFilter)) continue;

                if (!q.isEmpty()) {
                    String hay = AuroraI18n.foldForSearch(f.titleEn + " " + f.titleVi + " " + f.descEn + " " + f.descVi + " " + f.id);
                    if (!hay.contains(q)) continue;
                }

                secBox.addView(buildFeatureCard(f));
                secCount++;
                shown++;
            }
            if (secCount > 0) {
                featureListContainer.addView(AuroraComponents.makeSectionHeading(host, aurora,
                        CapCutI18n.t(sec.titleEn, sec.titleVi) + " (" + secCount + ")"));
                featureListContainer.addView(secBox);
            }
        }
        if (shown == 0) {
            TextView empty = new TextView(host);
            empty.setText(CapCutI18n.t("No matching features found.", "Không tìm thấy tính năng phù hợp."));
            empty.setTextColor(aurora.textSecondary);
            empty.setPadding(dp(8), dp(20), dp(8), dp(20));
            featureListContainer.addView(empty);
        }
    }

    private View buildFeatureCard(CapCutPatchFeature f) {
        LinearLayout card = makeCard(0);
        boolean applied = CapCutSettings.isApplied(f);
        String subtitle = f.description() + (f.buildTimeOnly
                ? CapCutI18n.t(" [Build-time]", " [Lúc vá]")
                : (applied ? "" : CapCutI18n.t(" [Not patched in this APK]", " [Chưa bật khi vá]")));
        LinearLayout row = AuroraComponents.makeSwitchRow(host, aurora, f.title(), subtitle,
                CapCutSettings.isFeatureToggledOn(f), (sw, checked) -> {
                    if (f.buildTimeOnly) {
                        sw.setCheckedImmediate(applied);
                        Toast.makeText(host, CapCutI18n.t("Configured at patch time.", "Tính năng cấu hình lúc vá APK."),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (f == CapCutPatchFeature.BIOMETRIC_APP_LOCK && !checked && CapCutAppLock.isLockEnabled()) {
                        sw.setCheckedImmediate(true);
                        CapCutAppLock.confirmSensitiveChange(host, () -> {
                            CapCutSettings.setFeatureToggled(f, false);
                            sw.setCheckedImmediate(false);
                            AuroraConfig.recordRecent(host, f.id);
                            rebuildHeroDashboard();
                            CapCutRuntime.refreshActiveWindow();
                        });
                        return;
                    }
                    CapCutSettings.setFeatureToggled(f, checked);
                    AuroraConfig.recordRecent(host, f.id);
                    rebuildHeroDashboard();
                    CapCutRuntime.refreshActiveWindow();
                });
        AuroraComponents.attachCopyFeatureNameOnLongPress(row, f.titleEn, aurora, CapCutSettings.getLanguage());
        card.addView(row);
        return card;
    }

    // --- Quick Studio Modals ---

    private void showDraftsModal() {
        final Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
        IO_EXEC.execute(() -> {
            List<CapCutDraftManager.DraftSummary> list = CapCutDraftManager.sortDraftsPinnedFirst(
                    CapCutDraftManager.scanLocalDrafts(appCtx));
            Set<String> pinned = CapCutSettings.getPinnedDrafts();
            CapCutDraftManager.StorageReport st = CapCutDraftManager.inspectStorage(appCtx);
            cachedStorageReport = st;
            boolean canPin = CapCutSettings.isFeatureActive(CapCutPatchFeature.PINNED_PROJECTS_LEDGER);
            StringBuilder sb = new StringBuilder();
            if (CapCutSettings.isFeatureActive(CapCutPatchFeature.PROJECT_STORAGE_BREAKDOWN)) {
                sb.append(CapCutDraftManager.formatStorageBreakdown(st, list)).append('\n');
            } else {
                sb.append(CapCutI18n.t("Free device storage: ", "Bộ nhớ trống: "))
                        .append(CapCutDraftManager.formatBytes(st.freeBytes)).append('\n');
            }
            if (CapCutSettings.isFeatureActive(CapCutPatchFeature.DRAFT_HEALTH_VERIFIER)) {
                CapCutDraftManager.DraftHealthReport hr = CapCutDraftManager.evaluateDraftHealth(list);
                sb.append(CapCutI18n.t(
                        "Draft Health: " + hr.healthyDrafts + "/" + hr.totalDrafts + " intact"
                                + (hr.missingMetaCount > 0 ? ", " + hr.missingMetaCount + " missing JSON" : "")
                                + (hr.emptyDraftCount > 0 ? ", " + hr.emptyDraftCount + " empty" : ""),
                        "Sức khỏe nháp: " + hr.healthyDrafts + "/" + hr.totalDrafts + " toàn vẹn"
                                + (hr.missingMetaCount > 0 ? ", " + hr.missingMetaCount + " thiếu JSON" : "")
                                + (hr.emptyDraftCount > 0 ? ", " + hr.emptyDraftCount + " trống" : ""))).append('\n');
            }
            sb.append(CapCutI18n.t("Drafts found: ", "Số dự án cục bộ: ")).append(list.size())
                    .append(" (★ ").append(pinned.size()).append(")")
                    .append(canPin ? (" — " + CapCutI18n.t("Tap any draft to pin/unpin.", "Chạm dự án để ghim/bỏ ghim.")) : "");
            String exportHist = CapCutSettings.getExportHistorySummary();
            if (!exportHist.isEmpty()) {
                sb.append("\n\n").append(CapCutI18n.t("Recent Exports:\n", "Lịch sử xuất gần đây:\n")).append(exportHist);
            }
            final String summary = sb.toString();
            host.runOnUiThread(() -> {
                if (host.isFinishing() || host.isDestroyed()) return;
                LinearLayout box = new LinearLayout(host);
                box.setOrientation(LinearLayout.VERTICAL);
                addModalText(box, CapCutI18n.t("On-Device Draft Inspector", "Soi Dự án nháp cục bộ"), summary);
                Dialog[] modalRef = new Dialog[1];
                if (list.isEmpty()) {
                    TextView empty = new TextView(host);
                    empty.setText(CapCutI18n.t("No local drafts detected in app storage yet.", "Chưa phát hiện dự án nháp cục bộ."));
                    empty.setTextColor(aurora.textSecondary);
                    empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                    empty.setPadding(0, dp(8), 0, dp(4));
                    box.addView(empty);
                } else {
                    for (int i = 0; i < Math.min(20, list.size()); i++) {
                        CapCutDraftManager.DraftSummary d = list.get(i);
                        boolean isPinned = pinned.contains(d.name);
                        String folder = CapCutWaveVEngine.getProjectFolder(d.name);
                        List<String> tags = CapCutWaveVEngine.getProjectTags(d.name);
                        StringBuilder metaSuffix = new StringBuilder();
                        if (!folder.isEmpty()) metaSuffix.append(" [").append(folder).append("]");
                        if (!tags.isEmpty()) metaSuffix.append(" #").append(String.join(" #", tags));
                        TextView row = new TextView(host);
                        row.setText((isPinned ? "★ " : "☆ ") + d.name + " — "
                                + CapCutDraftManager.formatBytes(d.sizeBytes)
                                + " (" + d.fileCount + " files)" + metaSuffix);
                        row.setTextColor(isPinned ? aurora.accent : aurora.textPrimary);
                        row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                        row.setPadding(dp(8), dp(8), dp(8), dp(8));
                        if (canPin) {
                            row.setOnClickListener(v -> {
                                boolean nowPinned = CapCutSettings.togglePinnedDraft(d.name);
                                Toast.makeText(host,
                                        nowPinned
                                                ? CapCutI18n.t("Pinned: ", "Đã ghim: ") + d.name
                                                : CapCutI18n.t("Unpinned: ", "Đã bỏ ghim: ") + d.name,
                                        Toast.LENGTH_SHORT).show();
                                if (modalRef[0] != null) modalRef[0].dismiss();
                                showDraftsModal();
                            });
                        }
                        box.addView(row);
                    }
                }
                if (CapCutSettings.isFeatureActive(CapCutPatchFeature.PROJECT_FOLDER_TAGS)) {
                    TextView orgBtn = AuroraComponents.makeButton(host, aurora,
                            CapCutI18n.t("Manage Project Folders & Tags", "Quản lý Thư mục & Nhãn dự án"), 1, v -> {
                                if (modalRef[0] != null) modalRef[0].dismiss();
                                CapCutWaveVEngine.openProjectTagOrganizerDialog(host);
                            });
                    LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    olp.topMargin = dp(8);
                    box.addView(orgBtn, olp);
                }
                modalRef[0] = AuroraComponents.createGlassModal(host, aurora, auroraConfig, box);
                modalRef[0].show();
            });
        });
    }

    private void showNotesModal() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        addModalHeader(box, CapCutI18n.t("Local Script & Shot-List Vault", "Sổ kịch bản & Timecode"));

        EditText titleIn = makeModalInput(CapCutI18n.t("Project title", "Tên dự án"));
        EditText tcIn = makeModalInput(CapCutI18n.t("Timecode (e.g. 00:15)", "Mốc giờ (vd 00:15)"));
        EditText noteIn = makeModalInput(CapCutI18n.t("Shot note / script cue...", "Ghi chú cảnh quay / lời thoại..."));
        box.addView(titleIn);
        box.addView(tcIn);
        box.addView(noteIn);

        Dialog[] ref = new Dialog[1];
        TextView addBtn = AuroraComponents.makeButton(host, aurora,
                CapCutI18n.t("Save Note", "Lưu ghi chú"), 0, v -> {
                    CapCutNotesVault.addNote(titleIn.getText().toString(),
                            tcIn.getText().toString(), noteIn.getText().toString());
                    if (ref[0] != null) ref[0].dismiss();
                    rebuildUi();
                });
        box.addView(addBtn);

        List<CapCutNotesVault.ProjectNote> notes = CapCutNotesVault.getNotes();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(8, notes.size()); i++) {
            CapCutNotesVault.ProjectNote n = notes.get(i);
            sb.append("[").append(n.timecode).append("] ").append(n.projectTitle).append(": ").append(n.body).append('\n');
        }
        if (sb.length() > 0) {
            TextView tv = new TextView(host);
            tv.setText(sb.toString());
            tv.setTextColor(aurora.textSecondary);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            tv.setPadding(0, dp(10), 0, dp(6));
            box.addView(tv);
        }
        ref[0] = AuroraComponents.createGlassModal(host, aurora, auroraConfig, box);
        ref[0].show();
    }

    private void showCleanerModal() {
        final Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
        IO_EXEC.execute(() -> {
            CapCutDraftManager.StorageReport st = CapCutDraftManager.inspectStorage(appCtx);
            cachedStorageReport = st;
            host.runOnUiThread(() -> {
                if (host.isFinishing() || host.isDestroyed()) return;
                LinearLayout box = new LinearLayout(host);
                box.setOrientation(LinearLayout.VERTICAL);
                addModalText(box, CapCutI18n.t("Safe Storage & Cache Cleaner", "Dọn Cache an toàn"),
                        CapCutI18n.t("Temp caches: " + CapCutDraftManager.formatBytes(st.cacheBytes)
                                        + "\nUser Projects/ drafts are strictly whitelisted and never deleted.",
                                "Cache tạm: " + CapCutDraftManager.formatBytes(st.cacheBytes)
                                        + "\nThư mục dự án Projects/ được bảo vệ tuyệt đối, không bị xóa."));
                Dialog[] ref = new Dialog[1];
                TextView cleanBtn = AuroraComponents.makeButton(host, aurora,
                        CapCutI18n.t("Clear Temp Caches Now", "Dọn sạch Cache tạm ngay"), 0, v -> {
                            v.setEnabled(false);
                            IO_EXEC.execute(() -> {
                                long freed = CapCutDraftManager.clearSafeCaches(appCtx);
                                cachedStorageReport = CapCutDraftManager.inspectStorage(appCtx);
                                host.runOnUiThread(() -> {
                                    if (!host.isFinishing() && !host.isDestroyed()) {
                                        Toast.makeText(host, CapCutI18n.t("Freed " + CapCutDraftManager.formatBytes(freed),
                                                "Đã giải phóng " + CapCutDraftManager.formatBytes(freed)), Toast.LENGTH_SHORT).show();
                                        if (ref[0] != null) ref[0].dismiss();
                                        rebuildUi();
                                    }
                                });
                            });
                        });
                box.addView(cleanBtn);
                ref[0] = AuroraComponents.createGlassModal(host, aurora, auroraConfig, box);
                ref[0].show();
            });
        });
    }

    private void showProfilesModal() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        addModalHeader(box, CapCutI18n.t("Quick Profiles (with Undo)", "Hồ sơ nhanh (Có Hoàn tác)"));
        Dialog[] ref = new Dialog[1];
        String[][] profs = {
                { "creator_pro", CapCutI18n.t("Creator Studio Pro", "Dựng phim Chuyên nghiệp") },
                { "privacy_shield", CapCutI18n.t("Maximum Privacy Shield", "Lá chắn Riêng tư Tối đa") },
                { "battery_saver", CapCutI18n.t("Cool & Battery Saver", "Mát máy & Tiết kiệm Pin") },
                { "defaults", CapCutI18n.t("Restore Defaults", "Khôi phục Mặc định") }
        };
        for (String[] pr : profs) {
            TextView b = AuroraComponents.makeButton(host, aurora, pr[1], 1, v -> {
                CapCutSettings.applyProfile(pr[0]);
                if (ref[0] != null) ref[0].dismiss();
                rebuildUi();
                CapCutRuntime.refreshActiveWindow();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(6);
            box.addView(b, lp);
        }
        TextView undo = AuroraComponents.makeButton(host, aurora, CapCutI18n.t("Undo Last Profile", "Hoàn tác hồ sơ"), 0, v -> {
            if (CapCutSettings.restoreUndoSnapshot()) {
                if (ref[0] != null) ref[0].dismiss();
                rebuildUi();
            }
        });
        box.addView(undo);
        ref[0] = AuroraComponents.createGlassModal(host, aurora, auroraConfig, box);
        ref[0].show();
    }

    private void showDisplayModal() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        addModalHeader(box, CapCutI18n.t("OLED Dimmer, Grid & Orientation", "Lọc đêm, Lưới & Xoay màn hình"));

        TextView dimLabel = new TextView(host);
        String dimBase = CapCutI18n.t("OLED night dimmer intensity", "Cường độ lọc đêm OLED");
        dimLabel.setText(dimBase + ": " + CapCutSettings.getDimmerLevel() + "%");
        dimLabel.setTextColor(aurora.textSecondary);
        dimLabel.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        box.addView(dimLabel);

        AuroraComponents.AuroraSlider dim = new AuroraComponents.AuroraSlider(
                host, aurora, 0, 65, 5, CapCutSettings.getDimmerLevel());
        int dimId = View.generateViewId();
        dim.setId(dimId);
        dimLabel.setLabelFor(dimId);
        dim.setUnit("%");
        dim.setContentDescription(dimBase);
        dim.setOnSliderChangeListener((v, fromUser) -> {
            if (fromUser) {
                CapCutSettings.setDimmerLevel(v);
                dimLabel.setText(dimBase + ": " + v + "%");
                CapCutRuntime.refreshActiveWindow();
            }
        });
        box.addView(dim);
        box.addView(AuroraComponents.makeSwitchRow(host, aurora,
                CapCutI18n.t("Warm Amber Tint", "Ám vàng dịu mắt"), null,
                CapCutSettings.isDimmerWarm(), (sw, c) -> {
                    CapCutSettings.setDimmerWarm(c);
                    CapCutRuntime.refreshActiveWindow();
                }));

        TextView gridBtn = AuroraComponents.makeButton(host, aurora,
                CapCutI18n.t("Cycle Grid: ", "Đổi lưới: ") + gridLabel(CapCutSettings.getGridStyle()), 1, v -> {
                    CapCutSettings.setGridStyle((CapCutSettings.getGridStyle() + 1) % 3);
                    ((TextView) v).setText(CapCutI18n.t("Cycle Grid: ", "Đổi lưới: ") + gridLabel(CapCutSettings.getGridStyle()));
                    CapCutRuntime.refreshActiveWindow();
                });
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        glp.bottomMargin = dp(8);
        box.addView(gridBtn, glp);

        TextView matteBtn = AuroraComponents.makeButton(host, aurora,
                CapCutI18n.t("Cycle Cinema Matte: ", "Đổi khung điện ảnh: ") + matteLabel(CapCutSettings.getMatteStyle()), 1, v -> {
                    CapCutSettings.setMatteStyle((CapCutSettings.getMatteStyle() + 1) % 4);
                    ((TextView) v).setText(CapCutI18n.t("Cycle Cinema Matte: ", "Đổi khung điện ảnh: ") + matteLabel(CapCutSettings.getMatteStyle()));
                    CapCutRuntime.refreshActiveWindow();
                });
        box.addView(matteBtn);
        showSimpleModal(box);
    }

    private void showAudioModal() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        addModalHeader(box, CapCutI18n.t("Studio Audio Controls", "Điều khiển Âm thanh Dựng phim"));

        TextView l1 = new TextView(host);
        String earBase = CapCutI18n.t("Ear-health max headphone volume", "Giới hạn âm lượng tai nghe an toàn");
        l1.setText(earBase + ": " + CapCutSettings.getEarSafePct() + "%");
        l1.setTextColor(aurora.textSecondary);
        l1.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        box.addView(l1);
        AuroraComponents.AuroraSlider ear = new AuroraComponents.AuroraSlider(
                host, aurora, 40, 95, 5, CapCutSettings.getEarSafePct());
        int earId = View.generateViewId();
        ear.setId(earId);
        l1.setLabelFor(earId);
        ear.setUnit("%");
        ear.setContentDescription(earBase);
        ear.setOnSliderChangeListener((v, fromUser) -> {
            if (fromUser) {
                CapCutSettings.setEarSafePct(v);
                l1.setText(earBase + ": " + v + "%");
            }
        });
        box.addView(ear);

        TextView l2 = new TextView(host);
        String loudBase = CapCutI18n.t("Preview loudness boost", "Khuếch đại nghe thử");
        l2.setText(loudBase + ": +" + CapCutSettings.getLoudnessMb() + " mB");
        l2.setTextColor(aurora.textSecondary);
        l2.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        box.addView(l2);
        AuroraComponents.AuroraSlider loud = new AuroraComponents.AuroraSlider(
                host, aurora, 0, 900, 100, CapCutSettings.getLoudnessMb());
        int loudId = View.generateViewId();
        loud.setId(loudId);
        l2.setLabelFor(loudId);
        loud.setUnit(" mB");
        loud.setContentDescription(loudBase);
        loud.setOnSliderChangeListener((v, fromUser) -> {
            if (fromUser) {
                CapCutSettings.setLoudnessMb(v);
                CapCutAudioController.syncPreviewLoudness();
                l2.setText(loudBase + ": +" + v + " mB");
            }
        });
        box.addView(loud);
        showSimpleModal(box);
    }

    private void showWaveVStudioModal() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        addModalHeader(box, CapCutI18n.t("Wave V Pro Editor & Bitrate Studio", "Công cụ Dựng phim Wave V & Bitrate"));

        CapCutWaveVEngine.ExportBitrateEstimate est1080 = CapCutWaveVEngine.estimateExportSize(1920, 1080, 30, 60, false, 192);
        CapCutWaveVEngine.ExportBitrateEstimate est4k = CapCutWaveVEngine.estimateExportSize(3840, 2160, 60, 60, true, 256);
        String calcText = (est1080 != null && est4k != null)
                ? ("1 min 1080p30: " + est1080.summary + "\n1 min 4K60: " + est4k.summary)
                : CapCutI18n.t("Enable 'On-device export bitrate estimator' to preview MP4 budgets.",
                        "Bật 'Máy tính ước lượng bitrate' để tính dung lượng MP4.");
        addModalText(box, CapCutI18n.t("Export Bitrate Estimator", "Ước lượng Bitrate xuất"), calcText);

        TextView spdBtn = AuroraComponents.makeButton(host, aurora,
                CapCutI18n.t("Cycle Preview Speed: ", "Đổi tốc độ xem trước: ")
                        + CapCutWaveVEngine.formatSpeedLabel(CapCutWaveVEngine.getPreviewSpeed()), 1, v -> {
                    float spd = CapCutWaveVEngine.cyclePreviewSpeed();
                    ((TextView) v).setText(CapCutI18n.t("Cycle Preview Speed: ", "Đổi tốc độ xem trước: ")
                            + CapCutWaveVEngine.formatSpeedLabel(spd));
                    CapCutRuntime.refreshActiveWindow();
                });
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp1.bottomMargin = dp(8);
        box.addView(spdBtn, lp1);

        TextView scrubBtn = AuroraComponents.makeButton(host, aurora,
                CapCutI18n.t("Scrub Multiplier: ", "Tỉ lệ kéo mịn: ") + CapCutSettings.getScrubMultiplierPct() + "%", 1, v -> {
                    int cur = CapCutSettings.getScrubMultiplierPct();
                    int next = cur <= 25 ? 50 : (cur <= 50 ? 75 : 25);
                    CapCutSettings.setScrubMultiplierPct(next);
                    ((TextView) v).setText(CapCutI18n.t("Scrub Multiplier: ", "Tỉ lệ kéo mịn: ") + next + "%");
                });
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp2.bottomMargin = dp(8);
        box.addView(scrubBtn, lp2);

        CapCutWaveVEngine.AudioHeadroomReading hr = CapCutWaveVEngine.pollAudioManagerHeadroom(host);
        String hrSummary = CapCutWaveVEngine.formatHeadroomBadge(hr, CapCutWaveVEngine.getLastActivePlaybackCount());
        addModalText(box, CapCutI18n.t("Live Preview A-B Loop & Audio Headroom", "Vòng lặp A-B & Đo mức Âm thanh trực tiếp"),
                CapCutI18n.t("A-B Loop: ", "Vòng lặp A-B: ") + CapCutWaveVEngine.formatAbLoopSummary()
                        + "  •  " + CapCutI18n.t("Audio: ", "Âm thanh: ") + hrSummary);

        LinearLayout abRow = new LinearLayout(host);
        abRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView markABtn = AuroraComponents.makeButton(host, aurora,
                CapCutI18n.t("Mark A", "Đặt mốc A"), 1, v -> {
                    boolean ok = CapCutWaveVEngine.markAbLoopAFromPlayhead();
                    Toast.makeText(host, ok
                            ? CapCutI18n.t("Marked A: " + CapCutWaveVEngine.formatTimecodeMs(CapCutWaveVEngine.getAbLoopInMs()),
                                    "Đã đặt A: " + CapCutWaveVEngine.formatTimecodeMs(CapCutWaveVEngine.getAbLoopInMs()))
                            : CapCutI18n.t("Enable Preview A-B loop region first", "Hãy bật Vòng lặp A-B trước"),
                            Toast.LENGTH_SHORT).show();
                    CapCutRuntime.refreshActiveWindow();
                });
        TextView markBBtn = AuroraComponents.makeButton(host, aurora,
                CapCutI18n.t("Mark B", "Đặt mốc B"), 1, v -> {
                    boolean ok = CapCutWaveVEngine.markAbLoopBFromPlayhead();
                    if (ok) {
                        CapCutWaveVEngine.evaluateAbLoopPosition(CapCutWaveVEngine.getLastPreviewPositionMs());
                    }
                    Toast.makeText(host, ok
                            ? CapCutI18n.t("Marked B: " + CapCutWaveVEngine.formatTimecodeMs(CapCutWaveVEngine.getAbLoopOutMs()),
                                    "Đã đặt B: " + CapCutWaveVEngine.formatTimecodeMs(CapCutWaveVEngine.getAbLoopOutMs()))
                            : CapCutI18n.t("Enable Preview A-B loop region first", "Hãy bật Vòng lặp A-B trước"),
                            Toast.LENGTH_SHORT).show();
                    CapCutRuntime.refreshActiveWindow();
                });
        TextView clearAbBtn = AuroraComponents.makeButton(host, aurora,
                CapCutI18n.t("Clear Loop", "Xóa A-B"), 2, v -> {
                    CapCutWaveVEngine.clearAbLoop();
                    Toast.makeText(host, CapCutI18n.t("Cleared A-B loop", "Đã xóa vùng lặp A-B"),
                            Toast.LENGTH_SHORT).show();
                    CapCutRuntime.refreshActiveWindow();
                });
        LinearLayout.LayoutParams abLp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        abLp1.setMarginEnd(dp(6));
        LinearLayout.LayoutParams abLp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        abLp2.setMarginEnd(dp(6));
        LinearLayout.LayoutParams abLp3 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        abRow.addView(markABtn, abLp1);
        abRow.addView(markBBtn, abLp2);
        abRow.addView(clearAbBtn, abLp3);
        LinearLayout.LayoutParams abRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        abRowLp.bottomMargin = dp(8);
        box.addView(abRow, abRowLp);

        TextView tagOrgBtn = AuroraComponents.makeButton(host, aurora,
                CapCutI18n.t("Project Folder & Tag Organizer", "Quản lý Thư mục & Nhãn dự án"), 1, v ->
                        CapCutWaveVEngine.openProjectTagOrganizerDialog(host));
        LinearLayout.LayoutParams lpTags = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpTags.bottomMargin = dp(8);
        box.addView(tagOrgBtn, lpTags);

        TextView dupBtn = AuroraComponents.makeButton(host, aurora,
                CapCutI18n.t("Scan Local Media Duplicates", "Quét clip trùng lặp cục bộ"), 0, v -> {
                    final Context appCtx = host.getApplicationContext() != null ? host.getApplicationContext() : host;
                    IO_EXEC.execute(() -> {
                        File ext = appCtx.getExternalFilesDir(null);
                        File target = ext != null ? new File(ext, "Projects") : appCtx.getFilesDir();
                        List<CapCutWaveVEngine.DuplicateGroup> dups = CapCutWaveVEngine.scanDuplicateClips(target);
                        long wasted = CapCutWaveVEngine.totalWastedBytes(dups);
                        host.runOnUiThread(() -> {
                            if (!host.isFinishing() && !host.isDestroyed()) {
                                Toast.makeText(host, CapCutI18n.t(
                                        "Duplicates: " + dups.size() + " groups (" + CapCutDraftManager.formatBytes(wasted) + ")",
                                        "Trùng lặp: " + dups.size() + " nhóm (" + CapCutDraftManager.formatBytes(wasted) + ")"),
                                        Toast.LENGTH_LONG).show();
                            }
                        });
                    });
                });
        box.addView(dupBtn);
        showSimpleModal(box);
    }

    private void showAppLockModal() {
        Runnable openPinEditor = () -> {
            if (host.isFinishing() || host.isDestroyed()) return;
            LinearLayout box = new LinearLayout(host);
            box.setOrientation(LinearLayout.VERTICAL);
            addModalHeader(box, CapCutI18n.t("Biometric & PBKDF2 PIN Lock", "Khóa Sinh trắc học & Mã PIN"));
            EditText pinIn = makeModalInput(CapCutI18n.t("4-12 digit PIN", "Nhập mã PIN 4-12 số"));
            pinIn.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
            pinIn.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
            pinIn.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
            box.addView(pinIn);
            Dialog[] ref = new Dialog[1];
            TextView saveBtn = AuroraComponents.makeButton(host, aurora,
                    CapCutI18n.t("Save PIN & Enable", "Lưu PIN & Bật khóa"), 0, v -> {
                        final String candidate = pinIn.getText().toString();
                        if (!CapCutAppLock.isValidPinFormat(candidate)) {
                            Toast.makeText(host, CapCutI18n.t("Enter 4-12 digits", "Vui lòng nhập 4-12 chữ số"), Toast.LENGTH_SHORT).show();
                            return;
                        }
                        v.setEnabled(false);
                        IO_EXEC.execute(() -> {
                            boolean saved = CapCutAppLock.setPin(candidate);
                            host.runOnUiThread(() -> {
                                v.setEnabled(true);
                                if (host.isFinishing() || host.isDestroyed()) return;
                                if (saved) {
                                    CapCutSettings.setFeatureToggled(CapCutPatchFeature.BIOMETRIC_APP_LOCK, true);
                                    Toast.makeText(host, CapCutI18n.t("PIN saved", "Đã lưu mã PIN"), Toast.LENGTH_SHORT).show();
                                    if (ref[0] != null) ref[0].dismiss();
                                    rebuildUi();
                                } else {
                                    Toast.makeText(host, CapCutI18n.t("Enter 4-12 digits", "Vui lòng nhập 4-12 chữ số"), Toast.LENGTH_SHORT).show();
                                }
                            });
                        });
                    });
            box.addView(saveBtn);
            ref[0] = AuroraComponents.createGlassModal(host, aurora, auroraConfig, box);
            CapCutAppLock.secureDialog(ref[0]);
            ref[0].show();
        };
        if (CapCutAppLock.isLockEnabled()) {
            CapCutAppLock.confirmSensitiveChange(host, openPinEditor);
        } else {
            openPinEditor.run();
        }
    }

    private void showDiagnosticsModal() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        StringBuilder sb = new StringBuilder();
        sb.append("Applied patches: ").append(CapCutSettings.getAppliedCount()).append('\n');
        sb.append("Active features: ").append(CapCutSettings.getActiveFeatureCount()).append('\n');
        sb.append("Total runtime hits: ").append(CapCutLogger.totalHookHits()).append("\n\n");
        for (Map.Entry<String, Integer> e : CapCutLogger.snapshotHookHits().entrySet()) {
            sb.append("• ").append(e.getKey()).append(": ").append(e.getValue()).append('\n');
        }
        addModalText(box, CapCutI18n.t("CapCut X0R Hook Diagnostics", "Chẩn đoán Hook CapCut X0R"), sb.toString());
        showSimpleModal(box);
    }

    private void showJsonBackupModal() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        addModalHeader(box, CapCutI18n.t("Settings JSON Backup", "Sao lưu Cài đặt JSON"));
        Dialog[] ref = new Dialog[1];
        TextView exp = AuroraComponents.makeButton(host, aurora,
                CapCutI18n.t("Copy JSON to Clipboard", "Sao chép JSON vào Clipboard"), 0, v -> {
                    ClipboardManager cm = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        ClipData clip = ClipData.newPlainText("CapCut X0R Backup", CapCutSettings.exportBackupJson());
                        CapCutPrivacyBridge.setSensitivePrimaryClip(cm, clip);
                        Toast.makeText(host, CapCutI18n.t("Backup copied", "Đã sao chép bản sao lưu"), Toast.LENGTH_SHORT).show();
                    }
                });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        box.addView(exp, lp);

        TextView imp = AuroraComponents.makeButton(host, aurora,
                CapCutI18n.t("Import JSON from Clipboard", "Nhập JSON từ Clipboard"), 1, v -> {
                    ClipboardManager cm = (ClipboardManager) host.getSystemService(Context.CLIPBOARD_SERVICE);
                    ClipData clip = cm != null ? cm.getPrimaryClip() : null;
                    CharSequence txt = (clip != null && clip.getItemCount() > 0) ? clip.getItemAt(0).getText() : null;
                    int n = CapCutSettings.importBackupJson(txt != null ? txt.toString() : null);
                    Toast.makeText(host, n >= 0
                            ? CapCutI18n.t("Restored " + n + " settings", "Đã khôi phục " + n + " cài đặt")
                            : CapCutI18n.t("Invalid backup JSON", "JSON sao lưu không hợp lệ"), Toast.LENGTH_SHORT).show();
                    if (n >= 0) {
                        if (ref[0] != null) ref[0].dismiss();
                        rebuildUi();
                    }
                });
        box.addView(imp);
        ref[0] = AuroraComponents.createGlassModal(host, aurora, auroraConfig, box);
        ref[0].show();
    }

    private void showSimpleModal(View box) {
        Dialog[] ref = new Dialog[1];
        TextView close = AuroraComponents.makeButton(host, aurora, CapCutI18n.t("Close", "Đóng"), 0, v -> {
            if (ref[0] != null) ref[0].dismiss();
            rebuildUi();
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(10);
        if (box instanceof LinearLayout) ((LinearLayout) box).addView(close, lp);
        ref[0] = AuroraComponents.createGlassModal(host, aurora, auroraConfig, box);
        ref[0].show();
    }

    private void addModalHeader(LinearLayout box, String title) {
        TextView h = new TextView(host);
        h.setText(title);
        h.setTextColor(aurora.textPrimary);
        h.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        h.setTypeface(Typeface.DEFAULT_BOLD);
        h.setPadding(0, 0, 0, dp(8));
        box.addView(h);
    }

    private void addModalText(LinearLayout box, String title, String content) {
        addModalHeader(box, title);
        TextView t = new TextView(host);
        t.setText(content);
        t.setTextColor(aurora.textSecondary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        t.setPadding(0, 0, 0, dp(8));
        box.addView(t);
    }

    private EditText makeModalInput(String hint) {
        EditText et = new EditText(host);
        et.setHint(hint);
        et.setHintTextColor(aurora.textMuted);
        et.setTextColor(aurora.textPrimary);
        et.setFilters(new InputFilter[] { new InputFilter.LengthFilter(256) });
        return et;
    }

    private LinearLayout makeCard(int glowColor) {
        LinearLayout card = new LinearLayout(host);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(12);
        card.setPadding(pad, dp(8), pad, dp(8));
        card.setBackground(AuroraGraphics.makeGlassCard(host, aurora, false, false, glowColor));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        card.setLayoutParams(lp);
        return card;
    }

    private String gridLabel(int style) {
        if (style == 1) return CapCutI18n.t("Golden Ratio", "Tỷ lệ vàng");
        if (style == 2) return "9:16 Safe";
        return "3x3";
    }

    private String matteLabel(int style) {
        if (style == 1) return "1.85:1";
        if (style == 2) return "4:5";
        if (style == 3) return "1:1";
        return "2.39:1";
    }

    private int dp(int v) {
        return AuroraMotion.dp(host, v);
    }
}
