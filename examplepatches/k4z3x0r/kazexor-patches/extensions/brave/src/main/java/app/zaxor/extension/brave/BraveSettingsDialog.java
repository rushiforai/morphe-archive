// extensions/brave/src/main/java/app/zaxor/extension/brave/BraveSettingsDialog.java
// Java / Android API 26+ / Aurora X0R v4.0 Control Hub for Brave X0R (96 Global Languages + 9 RTL + Support Center)

package app.zaxor.extension.brave;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

import app.zaxor.aurora.AuroraAboutDialog;
import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

@SuppressWarnings("unused")
public final class BraveSettingsDialog extends Dialog {

    private static final int ACCENT_ORANGE = Color.parseColor("#FF4500");
    private static final int ACCENT_LION = Color.parseColor("#FB542B");
    private static final int ACCENT_CORAL = Color.parseColor("#FF7654");

    private final Activity host;
    private AuroraConfig auroraConfig;
    private AuroraTokens.AuroraPalette aurora;
    private LinearLayout rootContainer;
    private LinearLayout featureListContainer;
    private LinearLayout heroHolder;
    private FrameLayout chipStripHolder;
    private String searchQuery = "";
    private String activeFilter = "ALL";

    public BraveSettingsDialog(Activity activity) {
        super(activity, android.R.style.Theme_Material_NoActionBar);
        this.host = activity;
    }

    private AuroraTokens.BrandSpec braveBrandSpec() {
        return new AuroraTokens.BrandSpec(
                "Brave X0R",
                "Privacy-First Multi-Channel Browser Suite",
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(host),
                ACCENT_ORANGE,
                ACCENT_LION,
                ACCENT_CORAL,
                "https://github.com/k4z3x0r/kazexor-patches",
                new String[]{
                        "Aurora X0R v4.0 UI Engine (5-Mode Theme Studio, Follow System, 96 Global Languages, 9 RTL & Support Center)",
                        "26 verified non-root patches for Brave Stable, Beta & Nightly: Zero-I/O Startup, AMOLED Black, 120Hz+, Clean NTP, Bloat Stripper, Tracking Sanitizer & Sensor Privacy",
                        "Strict Ethics: Paid Brave Origin / VPN / Leo subscription entitlements remain untouched",
                        "GPL-3.0 credits: heval99/Heval-Morphe-Patches, kveld9/kveld-morphe-patches, dh6k/morphe-patches, zimza1abim/kanye-morphe-patches & beepboopmachine/brave-patches"
                }
        );
    }

    private boolean isViUi() {
        return BraveI18n.isVietnamese();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, braveBrandSpec());
        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(aurora.bgTop));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
        }
        rootContainer = new LinearLayout(host);
        rootContainer.setOrientation(LinearLayout.VERTICAL);
        AuroraMotion.applySafeSystemBarInsets(rootContainer, 0, 0, 0, 680);
        setContentView(rootContainer);
        rebuildUi();
    }

    public void rebuildUi() {
        if (rootContainer == null) return;
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, braveBrandSpec());
        Window w = getWindow();
        if (w != null) AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
        if (AuroraConfig.hasLanguageModeStored(host)) {
            String globalLang = AuroraConfig.getLanguageMode(host);
            if (!globalLang.equals(BraveSettings.getLanguage())) {
                BraveSettings.setLanguage(globalLang);
            }
        }
        AuroraI18n.applyLayoutDirection(rootContainer, AuroraI18n.resolveForAurora(host, BraveI18n.isVietnamese()));
        rootContainer.setBackground(AuroraGraphics.makeCanvasBackground(aurora));
        rootContainer.removeAllViews();

        ScrollView scroll = new ScrollView(host);
        scroll.setFillViewport(true);
        LinearLayout body = new LinearLayout(host);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(14), dp(10), dp(14), dp(28));
        scroll.addView(body, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        heroHolder = new LinearLayout(host);
        heroHolder.setOrientation(LinearLayout.VERTICAL);
        rebuildHeroDashboard();
        LinearLayout.LayoutParams hhLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hhLp.bottomMargin = dp(10);
        body.addView(heroHolder, hhLp);

        if (BraveLogger.isSafeModeActive()) body.addView(buildSafeModeBanner());
        body.addView(buildMasterPauseCard());
        body.addView(buildSectionLabel(BraveI18n.t("Quick Studios & Tools", "Công cụ & Tiện ích nhanh")));
        body.addView(buildQuickStudiosGrid());
        body.addView(buildSearchBar());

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
        BraveWindowController.applyNightDimmerToDialog(host, this);
    }

    private void rebuildHeroDashboard() {
        if (heroHolder == null) return;
        heroHolder.removeAllViews();
        View hero = AuroraHubChrome.buildHeroDashboard(
                host, braveBrandSpec(), auroraConfig, aurora,
                BraveSettings.getActiveFeatureCount(), BraveSettings.getAppliedCount(),
                isViUi(), this::rebuildUi, this::dismiss);
        heroHolder.addView(hero, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private View buildSafeModeBanner() {
        LinearLayout card = makeCard(aurora.danger);
        TextView msg = new TextView(host);
        msg.setText(BraveI18n.t(
                "CrashGuard Safe Mode is active after repeated crashes. Non-security hooks are paused.",
                "Chế độ An toàn CrashGuard đang bật. Các hook thường đang tạm dừng."));
        msg.setTextColor(aurora.textPrimary);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        card.addView(msg);
        TextView btn = AuroraComponents.makeButton(host, aurora, BraveI18n.t("Exit Safe Mode", "Thoát An toàn"), 2, v -> {
            BraveLogger.clearSafeMode();
            rebuildUi();
        });
        card.addView(btn);
        return card;
    }

    private View buildMasterPauseCard() {
        LinearLayout card = makeCard(0);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout texts = new LinearLayout(host);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(host);
        title.setText(BraveI18n.t("Master Pause (Bypass non-security hooks)", "Tạm dừng toàn bộ (Trừ bảo mật)"));
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(title);

        TextView desc = new TextView(host);
        desc.setText(BraveI18n.t(
                "Temporarily restore stock Brave behavior without losing your toggles.",
                "Tạm trả Brave về hành vi gốc mà không mất các cài đặt đã bật."));
        desc.setTextColor(aurora.textSecondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        texts.addView(desc);

        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, BraveSettings.isMasterPaused());
        sw.setOnCheckedChangeListener((b, checked) -> {
            BraveSettings.setMasterPaused(checked);
            rebuildHeroDashboard();
            BraveRuntime.refreshActiveWindow();
        });
        card.setOnClickListener(v -> sw.toggle());
        card.addView(sw);
        return card;
    }

    private View buildQuickStudiosGrid() {
        LinearLayout grid = new LinearLayout(host);
        grid.setOrientation(LinearLayout.VERTICAL);

        String[][] items = {
                {"profiles", BraveI18n.t("Quick Profiles", "Hồ sơ nhanh"), BraveI18n.t("1-tap + Undo", "1 chạm + Hoàn tác")},
                {"display", BraveI18n.t("OLED Dimmer", "Lọc dịu mắt OLED"), BraveSettings.getDimmerLevel() + "% " + BraveI18n.t("tint", "giảm sáng")},
                {"diag", BraveI18n.t("Diagnostics", "Chẩn đoán"), BraveI18n.t("Hits & redacted logs", "Hook & log ẩn danh")},
                {"cache", BraveI18n.t("Cache Cleaner", "Dọn bộ nhớ đệm"), BraveI18n.t("Safe NIO cleanup", "Dọn an toàn")},
                {"backup", BraveI18n.t("JSON Backup", "Sao lưu JSON"), BraveI18n.t("Export / Import", "Xuất / Nhập")},
                {"about", BraveI18n.t("About & GPL", "Thông tin & GPL"), "v" + BuildConfig.BUNDLE_VERSION}
        };

        for (int r = 0; r < items.length; r += 2) {
            LinearLayout row = new LinearLayout(host);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 2 && (r + c) < items.length; c++) {
                final String id = items[r + c][0];
                LinearLayout tile = new LinearLayout(host);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setPadding(dp(12), dp(10), dp(12), dp(10));
                tile.setBackground(AuroraGraphics.makeGlassCard(host, aurora, true, true, 0));

                TextView t = new TextView(host);
                t.setText(items[r + c][1]);
                t.setTextColor(aurora.textPrimary);
                t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                t.setTypeface(Typeface.DEFAULT_BOLD);
                tile.addView(t);

                TextView s = new TextView(host);
                s.setText(items[r + c][2]);
                s.setTextColor(aurora.textSecondary);
                s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                tile.addView(s);

                tile.setOnClickListener(v -> openQuickStudio(id));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMargins(c == 0 ? 0 : dp(4), 0, c == 0 ? dp(4) : 0, dp(8));
                row.addView(tile, lp);
            }
            grid.addView(row);
        }
        return grid;
    }

    private void openQuickStudio(String id) {
        if ("profiles".equals(id)) showQuickProfilesDialog();
        else if ("display".equals(id)) showDimmerDialog();
        else if ("diag".equals(id)) showDiagnosticsDialog();
        else if ("cache".equals(id)) {
            long freed = BraveWindowController.clearAppCacheSafely(host);
            String msg = String.format(Locale.US, "%.2f MB", freed / (1024.0 * 1024.0));
            Toast.makeText(host, BraveI18n.t("Cleared cache: ", "Đã dọn cache: ") + msg, Toast.LENGTH_SHORT).show();
        } else if ("backup".equals(id)) showBackupDialog();
        else if ("about".equals(id)) AuroraAboutDialog.show(host, braveBrandSpec(),
                BraveSettings.getActiveFeatureCount(), BraveSettings.getAppliedCount(), isViUi());
    }

    private void showQuickProfilesDialog() {
        String[] labels = BraveSettings.hasProfileUndoSnapshot()
                ? new String[]{
                        BraveI18n.t("Stealth Fortress (Telemetry + Sensors + Tracker Strip)", "Pháo đài Ẩn danh (Chặn telemetry + cảm biến + tracker)"),
                        BraveI18n.t("Clean Minimalist (Ad-Free NTP + Zero Bloat Menu)", "Tối giản Sạch sẽ (Tab mới sạch + Gỡ menu rác)"),
                        BraveI18n.t("Night OLED (AMOLED Black + 120Hz + Warm Dimmer)", "Đêm OLED (Đen thuần + 120Hz + Lọc dịu mắt)"),
                        BraveI18n.t("Undo Last Quick Profile", "Hoàn tác hồ sơ vừa áp dụng")
                }
                : new String[]{
                        BraveI18n.t("Stealth Fortress (Telemetry + Sensors + Tracker Strip)", "Pháo đài Ẩn danh (Chặn telemetry + cảm biến + tracker)"),
                        BraveI18n.t("Clean Minimalist (Ad-Free NTP + Zero Bloat Menu)", "Tối giản Sạch sẽ (Tab mới sạch + Gỡ menu rác)"),
                        BraveI18n.t("Night OLED (AMOLED Black + 120Hz + Warm Dimmer)", "Đêm OLED (Đen thuần + 120Hz + Lọc dịu mắt)")
                };
        new AlertDialog.Builder(host)
                .setTitle(BraveI18n.t("Quick Profiles", "Hồ sơ nhanh"))
                .setItems(labels, (d, which) -> {
                    boolean ok;
                    if (which == 0) ok = BraveSettings.applyQuickProfile("stealth_fortress");
                    else if (which == 1) ok = BraveSettings.applyQuickProfile("clean_minimal");
                    else if (which == 2) ok = BraveSettings.applyQuickProfile("night_oled");
                    else ok = BraveSettings.undoLastQuickProfile();
                    if (ok) {
                        rebuildUi();
                        BraveRuntime.refreshActiveWindow();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showDimmerDialog() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(12), dp(18), dp(8));

        TextView lbl = new TextView(host);
        lbl.setText(BraveI18n.t("Dimmer intensity: ", "Độ tối lọc dịu mắt: ") + BraveSettings.getDimmerLevel() + "%");
        box.addView(lbl);

        SeekBar sb = new SeekBar(host);
        sb.setMax(65);
        sb.setProgress(BraveSettings.getDimmerLevel());
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                lbl.setText(BraveI18n.t("Dimmer intensity: ", "Độ tối lọc dịu mắt: ") + progress + "%");
                BraveSettings.setDimmerLevel(progress);
                BraveRuntime.refreshActiveWindow();
                BraveWindowController.applyNightDimmerToDialog(host, BraveSettingsDialog.this);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        box.addView(sb);

        CheckBox warm = new CheckBox(host);
        warm.setText(BraveI18n.t("Warm amber blue-light filter", "Ánh sáng ấm lọc tia xanh"));
        warm.setChecked(BraveSettings.isDimmerWarm());
        warm.setOnCheckedChangeListener((b, c) -> {
            BraveSettings.setDimmerWarm(c);
            BraveRuntime.refreshActiveWindow();
        });
        box.addView(warm);

        CheckBox awake = new CheckBox(host);
        awake.setText(BraveI18n.t("Keep screen awake while reading", "Giữ sáng màn hình khi đọc"));
        awake.setChecked(BraveSettings.isKeepAwakeEnabled());
        awake.setOnCheckedChangeListener((b, c) -> {
            BraveSettings.setKeepAwakeEnabled(c);
            BraveRuntime.refreshActiveWindow();
        });
        box.addView(awake);

        new AlertDialog.Builder(host)
                .setTitle(BraveI18n.t("OLED Comfort & Reading", "Lọc dịu mắt OLED & Đọc bài"))
                .setView(box)
                .setPositiveButton(android.R.string.ok, (d, w) -> rebuildUi())
                .show();
    }

    private void showDiagnosticsDialog() {
        String report = "=== Brave X0R Diagnostics (Redacted) ===\n"
                + "Bundle: v" + BuildConfig.BUNDLE_VERSION + " | Applied: " + BraveSettings.getAppliedCount()
                + " | Active: " + BraveSettings.getActiveFeatureCount() + "\n\n"
                + "--- Live Hook Hits ---\n" + BraveHooks.formatHitStats() + "\n\n"
                + "--- Redacted Logs ---\n" + BraveLogger.dumpRedactedLogs();
        new AlertDialog.Builder(host)
                .setTitle(BraveI18n.t("Diagnostics & Hook Stats", "Chẩn đoán & Thống kê Hook"))
                .setMessage(report)
                .setPositiveButton(BraveI18n.t("Copy Redacted", "Sao chép ẩn danh"), (d, w) -> {
                    BraveRuntime.copySensitiveToClipboard(host, "Brave X0R Diagnostics", report);
                    Toast.makeText(host, BraveI18n.t("Copied redacted diagnostics", "Đã sao chép chẩn đoán ẩn danh"), Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton(BraveI18n.t("Clear Logs", "Xóa log"), (d, w) -> BraveLogger.clearLogs())
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showBackupDialog() {
        String[] opts = {
                BraveI18n.t("Export JSON via File Picker (SAF)", "Xuất tệp JSON (SAF)"),
                BraveI18n.t("Import JSON via File Picker (SAF)", "Nhập tệp JSON (SAF)"),
                BraveI18n.t("Copy JSON to Clipboard", "Sao chép JSON vào khay nhớ tạm")
        };
        new AlertDialog.Builder(host)
                .setTitle(BraveI18n.t("JSON Settings Backup", "Sao lưu cài đặt JSON"))
                .setItems(opts, (d, which) -> {
                    if (which == 0 && host instanceof BraveSettingsActivity) {
                        ((BraveSettingsActivity) host).launchSafExportJson();
                    } else if (which == 1 && host instanceof BraveSettingsActivity) {
                        ((BraveSettingsActivity) host).launchSafImportJson();
                    } else if (which == 2) {
                        BraveRuntime.copySensitiveToClipboard(host, "Brave X0R Settings JSON", BraveSettings.exportJson());
                        Toast.makeText(host, BraveI18n.t("Copied JSON backup", "Đã sao chép JSON"), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private View buildSearchBar() {
        EditText et = new EditText(host);
        et.setHint(BraveI18n.t("Search Brave X0R patches...", "Tìm kiếm bản vá Brave X0R..."));
        et.setText(searchQuery);
        et.setTextColor(aurora.textPrimary);
        et.setHintTextColor(aurora.textSecondary);
        et.setSingleLine(true);
        et.setPadding(dp(12), dp(10), dp(12), dp(10));
        et.setBackground(AuroraGraphics.makeGlassCard(host, aurora, false, false, 0));
        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString() : "";
                renderFeatureList();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(4);
        lp.bottomMargin = dp(8);
        et.setLayoutParams(lp);
        return et;
    }

    private void refreshCategoryChips() {
        if (chipStripHolder == null) return;
        chipStripHolder.removeAllViews();
        HorizontalScrollView hsv = new HorizontalScrollView(host);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        String[][] cats = {
                {"ALL", BraveI18n.t("All", "Tất cả")},
                {"PRIVACY", BraveI18n.t("Privacy", "Quyền riêng tư")},
                {"UI", BraveI18n.t("Ads & Clean UI", "Quảng cáo & UI")},
                {"PERF", BraveI18n.t("Perf & Tabs", "Hiệu năng & Tab")},
                {"SYSTEM", BraveI18n.t("Display & System", "Hiển thị & Hệ thống")}
        };
        for (String[] c : cats) {
            boolean sel = c[0].equals(activeFilter);
            TextView chip = new TextView(host);
            chip.setText(c[1]);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            chip.setTypeface(sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            chip.setTextColor(sel ? Color.WHITE : aurora.textPrimary);
            chip.setPadding(dp(12), dp(6), dp(12), dp(6));
            if (sel) {
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(ACCENT_ORANGE);
                bg.setCornerRadius(dp(16));
                chip.setBackground(bg);
            } else {
                chip.setBackground(AuroraGraphics.makeGlassCard(host, aurora, false, false, 0));
            }
            chip.setOnClickListener(v -> {
                activeFilter = c[0];
                refreshCategoryChips();
                renderFeatureList();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(dp(6));
            row.addView(chip, lp);
        }
        hsv.addView(row);
        chipStripHolder.addView(hsv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void renderFeatureList() {
        if (featureListContainer == null) return;
        featureListContainer.removeAllViews();
        String folded = BraveI18n.foldForSearch(searchQuery);
        for (BravePatchFeature f : BravePatchFeature.values()) {
            if (!"ALL".equals(activeFilter) && !activeFilter.equals(f.category)) continue;
            if (!BraveI18n.matchesQuery(folded, f.titleEn, f.titleVi, f.descEn, f.descVi, f.featureId)) continue;
            featureListContainer.addView(buildFeatureCard(f));
        }
    }

    private View buildFeatureCard(BravePatchFeature f) {
        boolean applied = BraveSettings.isApplied(f);
        LinearLayout card = makeCard(0);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout texts = new LinearLayout(host);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(host);
        String badge = !applied ? " [Not Patched]" : (f.isBuildTimeOnly() ? " [Build-Time]" : "");
        title.setText(BraveI18n.t(f.titleEn, f.titleVi) + badge);
        title.setTextColor(applied ? aurora.textPrimary : aurora.textSecondary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(title);

        TextView desc = new TextView(host);
        desc.setText(BraveI18n.t(f.descEn, f.descVi));
        desc.setTextColor(aurora.textSecondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        texts.addView(desc);

        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (applied && !f.isBuildTimeOnly()) {
            AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, BraveSettings.isFeatureToggledOn(f));
            sw.setOnCheckedChangeListener((b, checked) -> {
                BraveSettings.setFeatureEnabled(f, checked);
                rebuildHeroDashboard();
                BraveRuntime.refreshActiveWindow();
            });
            card.setOnClickListener(v -> sw.toggle());
            card.addView(sw);
        }
        return card;
    }

    private View buildSectionLabel(String text) {
        TextView tv = new TextView(host);
        tv.setText(text);
        tv.setTextColor(aurora.textSecondary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(2), dp(8), dp(2), dp(6));
        return tv;
    }

    private LinearLayout makeCard(int borderOverride) {
        LinearLayout card = new LinearLayout(host);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        card.setBackground(AuroraGraphics.makeGlassCard(host, aurora, borderOverride != 0, false, borderOverride));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(4);
        lp.bottomMargin = dp(4);
        card.setLayoutParams(lp);
        return card;
    }

    private int dp(int value) {
        return Math.round(value * host.getResources().getDisplayMetrics().density);
    }
}
