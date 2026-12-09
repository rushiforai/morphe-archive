// extensions/gboard/src/main/java/app/zaxor/extension/gboard/GboardSettingsDialog.java
// Java / Android API 26+ / Aurora X0R v3.5 Control Hub for Gboard X0R (53 Global Languages + RTL + Support Center)

package app.zaxor.extension.gboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.zaxor.aurora.AuroraAboutDialog;
import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraLanguagePickerDialog;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

@SuppressWarnings("unused")
public final class GboardSettingsDialog extends Dialog {

    private static final int ACCENT_BLUE = Color.parseColor("#4285F4");
    private static final int ACCENT_TEAL = Color.parseColor("#00BFA5");
    private static final int ACCENT_AMBER = Color.parseColor("#FBBC04");

    private final Activity host;
    private AuroraConfig auroraConfig;
    private AuroraTokens.AuroraPalette aurora;
    private LinearLayout rootContainer;
    private LinearLayout featureListContainer;
    private LinearLayout heroHolder;
    private FrameLayout chipStripHolder;
    private EditText searchInput;

    private String searchQuery = "";
    private String activeFilter = "ALL";

    public GboardSettingsDialog(Activity activity) {
        super(activity, android.R.style.Theme_Material_NoActionBar);
        this.host = activity;
    }

    private AuroraTokens.BrandSpec gboardBrandSpec() {
        return new AuroraTokens.BrandSpec(
                "Gboard X0R",
                "Dynamic Flag Engine & Privacy Suite",
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(host),
                ACCENT_BLUE,
                ACCENT_TEAL,
                ACCENT_AMBER,
                "https://github.com/k4z3x0r/kazexor-patches",
                new String[]{
                        "Aurora X0R v3.5 UI Engine (5-Mode Theme Studio, Follow System, 53 Global Languages, RTL & Support Center)",
                        "48 non-root patches for Gboard 18.8.3 with Zero-R8 Dynamic Flag Engine, Super Clipboard, Zero Inset, AMOLED, Snippet Vault & Wave V UX/Privacy Guards",
                        "Zero AICore Startup Crash Guard: AI Writing Tools / OCR / Rambler stay opt-in until toggled",
                        "GPL-3.0 credits: assc0d3r/GLYPHCHEMY, jasonwu1994, JZ6/Flexboard, kveld9, ImNoammm & MorpheApp"
                }
        );
    }

    private boolean isViUi() {
        return GboardI18n.isVietnamese();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, gboardBrandSpec());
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
        aurora = AuroraTokens.resolve(host, auroraConfig, gboardBrandSpec());
        Window w = getWindow();
        if (w != null) {
            AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
        }
        if (AuroraConfig.hasLanguageModeStored(host)) {
            String globalLang = AuroraConfig.getLanguageMode(host);
            if (!globalLang.equals(GboardSettings.getLanguage())) {
                GboardSettings.setLanguage(globalLang);
            }
        }
        AuroraI18n.applyLayoutDirection(rootContainer, AuroraI18n.resolveForAurora(host, GboardI18n.isVietnamese()));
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
        LinearLayout.LayoutParams hhLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hhLp.bottomMargin = dp(10);
        body.addView(heroHolder, hhLp);

        if (GboardLogger.isSafeModeActive()) {
            body.addView(buildSafeModeBanner());
        }
        body.addView(buildMasterPauseCard());
        body.addView(buildSectionLabel(GboardI18n.t("Quick Studios & Tuning", "Phòng tùy chỉnh nhanh")));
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
        GboardWindowController.applyNightDimmerToDialog(host, this);
    }

    private void rebuildHeroDashboard() {
        if (heroHolder == null) return;
        heroHolder.removeAllViews();
        View hero = AuroraHubChrome.buildHeroDashboard(
                host, gboardBrandSpec(), auroraConfig, aurora,
                GboardSettings.getActiveFeatureCount(), GboardSettings.getAppliedCount(),
                isViUi(), this::rebuildUi, this::dismiss);
        heroHolder.addView(hero, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private View buildSafeModeBanner() {
        LinearLayout card = makeCard(aurora.danger, aurora.danger);
        TextView msg = new TextView(host);
        msg.setText(GboardI18n.t(
                "CrashGuard Safe Mode is active after repeated crashes. Runtime hooks are paused.",
                "Chế độ An toàn CrashGuard đang bật sau nhiều lần văng app. Các hook đang tạm dừng."));
        msg.setTextColor(aurora.textPrimary);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        card.addView(msg);

        TextView clearBtn = AuroraComponents.makeButton(host, aurora,
                GboardI18n.t("Exit Safe Mode", "Thoát Chế độ An toàn"), 2, v -> {
                    GboardLogger.clearSafeMode();
                    rebuildUi();
                    GboardRuntime.refreshActiveWindow();
                });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(8);
        card.addView(clearBtn, blp);
        return card;
    }

    private View buildMasterPauseCard() {
        LinearLayout card = makeCard(0, 0);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout texts = new LinearLayout(host);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(host);
        title.setText(GboardI18n.t("Master Pause (Bypass runtime hooks)", "Tạm dừng toàn bộ hook runtime"));
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(title);

        TextView desc = new TextView(host);
        desc.setText(GboardI18n.t(
                "Temporarily restore stock Gboard flags & behavior without losing your toggles.",
                "Tạm trả Gboard về cờ gốc mà không làm mất các cấu hình đã bật."));
        desc.setTextColor(aurora.textSecondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        desc.setPadding(0, dp(2), dp(8), 0);
        texts.addView(desc);

        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, GboardSettings.isMasterPaused());
        sw.setContentDescription(GboardI18n.t("Master Pause", "Tạm dừng toàn bộ"));
        sw.setOnCheckedChangeListener((btn, checked) -> {
            GboardSettings.setMasterPaused(checked);
            rebuildHeroDashboard();
            GboardRuntime.refreshActiveWindow();
        });
        card.setOnClickListener(v -> sw.toggle());
        card.addView(sw);
        return card;
    }

    private View buildQuickStudiosGrid() {
        LinearLayout grid = new LinearLayout(host);
        grid.setOrientation(LinearLayout.VERTICAL);

        int snippets = GboardSnippetVault.getSnippets().size();
        int shortcutsCount = GboardWaveVHelpers.getPersonalShortcuts().size();
        boolean imeReady = GboardWindowController.isThisImeEnabled(host);

        String[][] items = {
                {"toolbar", GboardI18n.t("Toolbar & Inset", "Thanh công cụ & Cằm"),
                        GboardSettings.getToolbarItemCount() + " icons · " + GboardSettings.getBottomPaddingPx() + "px"},
                {"clipboard", GboardI18n.t("Clipboard Studio", "Siêu Clipboard"),
                        GboardSettings.getClipboardRetentionHours() + "h · " + GboardSettings.getClipboardUnpinnedLimit() + " items · " + GboardSettings.getClipboardGridColumns() + " cols"},
                {"snippets", GboardI18n.t("Snippet Vault", "Kho mẫu câu"),
                        snippets + " " + GboardI18n.t("saved offline", "lưu cục bộ")},
                {"shortcuts", GboardI18n.t("Text Shortcuts", "Phím tắt văn bản"),
                        shortcutsCount + " " + GboardI18n.t("JSON backup", "sao lưu JSON")},
                {"ime", GboardI18n.t("IME & Restart", "Bàn phím & Khởi động lại"),
                        imeReady ? GboardI18n.t("Enabled · Tap actions", "Đã bật · Tùy chọn nhanh")
                                : GboardI18n.t("Tap to enable IME", "Chạm để bật bàn phím")},
                {"profiles", GboardI18n.t("Quick Profiles", "Hồ sơ nhanh"),
                        GboardI18n.t("1-tap + Undo", "1 chạm + Hoàn tác")},
                {"display", GboardI18n.t("OLED Dimmer", "Lọc dịu mắt OLED"),
                        GboardSettings.getDimmerLevel() + "% " + GboardI18n.t("tint", "giảm sáng")},
                {"diag", GboardI18n.t("Flag Hits & Logs", "Thống kê cờ & Log"),
                        GboardFlagEngine.getTotalOverrides() + " " + GboardI18n.t("overrides", "lượt ghi đè")},
                {"cache", GboardI18n.t("Cache Cleaner", "Dọn bộ nhớ đệm"),
                        GboardI18n.t("Safe NIO cleanup", "Dọn rác an toàn")},
                {"backup", GboardI18n.t("JSON Backup", "Sao lưu JSON"),
                        GboardI18n.t("Export / Import", "Xuất / Nhập")},
                {"about", GboardI18n.t("About & GPL", "Thông tin & GPL"),
                        "v" + BuildConfig.BUNDLE_VERSION}
        };

        for (int r = 0; r < items.length; r += 2) {
            LinearLayout row = new LinearLayout(host);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 2 && (r + c) < items.length; c++) {
                final String id = items[r + c][0];
                LinearLayout tile = new LinearLayout(host);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setBackground(AuroraGraphics.makeGlassCard(host, aurora, true, true, 0));
                tile.setPadding(dp(12), dp(11), dp(12), dp(11));
                tile.setClickable(true);
                tile.setFocusable(true);
                AuroraMotion.attachSpringPress(tile, aurora);

                TextView t = new TextView(host);
                t.setText(items[r + c][1]);
                t.setTextColor(aurora.textPrimary);
                t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                t.setTypeface(Typeface.DEFAULT_BOLD);
                tile.addView(t);

                TextView s = new TextView(host);
                s.setText(items[r + c][2]);
                s.setTextColor(AuroraTokens.ensureReadableInk(aurora.accentInk, aurora.cardElevated, 5.2));
                s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                s.setPadding(0, dp(2), 0, 0);
                tile.addView(s);

                tile.setOnClickListener(v -> openStudioModal(id));

                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                tlp.setMargins(c == 0 ? 0 : dp(4), 0, c == 0 ? dp(4) : 0, dp(8));
                row.addView(tile, tlp);
            }
            grid.addView(row);
        }
        return grid;
    }

    private View buildSearchBar() {
        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int applied = GboardSettings.getAppliedCount();
        LinearLayout bar = AuroraComponents.makeSearchBar(
                host, aurora,
                GboardI18n.t("Search " + applied + " features…", "Tìm " + applied + " tính năng…"),
                searchQuery,
                new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                    @Override
                    public void afterTextChanged(Editable s) {
                        searchQuery = s != null ? s.toString() : "";
                        renderFeatureList();
                    }
                });
        View found = bar.findViewWithTag("aurora-search-input");
        if (found instanceof EditText) searchInput = (EditText) found;
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        barLp.setMarginEnd(dp(8));
        row.addView(bar, barLp);

        TextView langChip = AuroraComponents.makeChip(host, aurora,
                "Aa " + AuroraI18n.chipLabel(GboardSettings.getLanguage()), false, aurora.accentSecondary, v ->
                        AuroraLanguagePickerDialog.show(host, gboardBrandSpec(), GboardSettings.getLanguage(), chosen -> {
                            GboardSettings.setLanguage(chosen);
                            rebuildUi();
                        }));
        row.addView(langChip, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(4);
        lp.bottomMargin = dp(8);
        row.setLayoutParams(lp);
        return row;
    }

    private void refreshCategoryChips() {
        if (chipStripHolder == null) return;
        chipStripHolder.removeAllViews();
        HorizontalScrollView hsv = new HorizontalScrollView(host);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(2), 0, dp(10));

        addChip(row, GboardI18n.t("All", "Tất cả"), "ALL", aurora.accent);
        addChip(row, GboardI18n.t("Active", "Đang bật"), "ACTIVE", aurora.success);
        addChip(row, GboardI18n.t("Inactive", "Đang tắt"), "INACTIVE", aurora.accentSecondary);
        addChip(row, GboardI18n.t("★ Favorites", "★ Yêu thích"), "FAVORITES", 0xFFF59E0B);
        addChip(row, GboardI18n.t("◷ Recent", "◷ Gần đây"), "RECENTS", aurora.accentTertiary);
        for (GboardPatchFeature.Section sec : GboardPatchFeature.Section.values()) {
            addChip(row, sec.title(), sec.name(), aurora.accent);
        }
        hsv.addView(row);
        chipStripHolder.addView(hsv);
    }

    private void addChip(LinearLayout row, String label, String key, int accentOverride) {
        boolean selected = key.equals(activeFilter);
        TextView chip = AuroraComponents.makeChip(host, aurora, label, selected, accentOverride, v -> {
            if (!key.equals(activeFilter)) {
                activeFilter = key;
                refreshCategoryChips();
                renderFeatureList();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(6));
        row.addView(chip, lp);
    }

    private void renderFeatureList() {
        if (featureListContainer == null) return;
        featureListContainer.removeAllViews();
        String folded = GboardI18n.foldForSearch(searchQuery);
        Set<String> favs = "FAVORITES".equals(activeFilter) ? AuroraConfig.getFavorites(host) : null;
        List<String> recents = "RECENTS".equals(activeFilter) ? AuroraConfig.getRecents(host) : null;
        boolean isSmart = "ALL".equals(activeFilter) || "ACTIVE".equals(activeFilter)
                || "INACTIVE".equals(activeFilter) || "FAVORITES".equals(activeFilter)
                || "RECENTS".equals(activeFilter);
        int shown = 0;

        for (GboardPatchFeature.Section sec : GboardPatchFeature.Section.values()) {
            if (!isSmart && !sec.name().equals(activeFilter)) continue;
            boolean headerAdded = false;
            for (GboardPatchFeature f : GboardPatchFeature.values()) {
                if (f.section != sec) continue;
                if (!GboardSettings.isApplied(f)) continue;
                String fid = "gb_" + f.featureId;
                boolean isOn = f.isBuildTimeOnly() || GboardSettings.isFeatureToggledOn(f);
                if ("ACTIVE".equals(activeFilter) && !isOn) continue;
                if ("INACTIVE".equals(activeFilter) && isOn) continue;
                if ("FAVORITES".equals(activeFilter) && (favs == null || !favs.contains(fid))) continue;
                if ("RECENTS".equals(activeFilter) && (recents == null || !recents.contains(fid))) continue;
                if (!GboardI18n.matchesQuery(folded, f.titleEn, f.titleVi, f.descEn, f.descVi, f.featureId)) continue;
                if (!headerAdded) {
                    featureListContainer.addView(buildSectionLabel(sec.title()));
                    headerAdded = true;
                }
                featureListContainer.addView(buildFeatureRow(f));
                shown++;
            }
        }

        if (shown == 0) {
            TextView empty = new TextView(host);
            empty.setText(GboardI18n.t("No matching features found.", "Không tìm thấy tính năng phù hợp."));
            empty.setTextColor(aurora.textSecondary);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(24), 0, dp(24));
            featureListContainer.addView(empty);
        }
    }

    private View buildFeatureRow(GboardPatchFeature f) {
        LinearLayout card = makeCard(0, 0);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout texts = new LinearLayout(host);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(host);
        title.setText(f.title());
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(title);

        TextView desc = new TextView(host);
        desc.setText(f.description());
        desc.setTextColor(aurora.textSecondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        desc.setPadding(0, dp(2), dp(8), 0);
        texts.addView(desc);

        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final String fid = "gb_" + f.featureId;
        View star = AuroraHubChrome.makeFavoriteStarButton(host, aurora, fid, () -> {
            if ("FAVORITES".equals(activeFilter)) renderFeatureList();
        });
        LinearLayout.LayoutParams starLp = new LinearLayout.LayoutParams(dp(48), dp(48));
        starLp.setMarginEnd(dp(2));
        card.addView(star, starLp);

        if (f.isBuildTimeOnly()) {
            TextView tag = new TextView(host);
            tag.setText(GboardI18n.t("APPLIED", "ĐÃ VÁ"));
            tag.setTextColor(AuroraTokens.ensureReadableInk(aurora.success, aurora.cardBase, 4.8));
            tag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            tag.setTypeface(Typeface.DEFAULT_BOLD);
            tag.setPadding(dp(10), dp(4), dp(10), dp(4));
            GradientDrawable tagBg = new GradientDrawable();
            tagBg.setColor(AuroraTokens.withAlpha(aurora.success, aurora.dark ? 40 : 28));
            tagBg.setCornerRadius(dp(10));
            tagBg.setStroke(dp(1), AuroraTokens.withAlpha(aurora.success, 110));
            tag.setBackground(tagBg);
            card.addView(tag);
        } else {
            AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, GboardSettings.isFeatureToggledOn(f));
            sw.setContentDescription(f.title());
            sw.setOnCheckedChangeListener((btn, checked) -> {
                AuroraConfig.recordRecent(host, fid);
                GboardSettings.setFeatureEnabled(f, checked);
                rebuildHeroDashboard();
                GboardRuntime.refreshActiveWindow();
            });
            card.setOnClickListener(v -> sw.toggle());
            card.addView(sw);
        }
        return card;
    }

    // ---- Interactive Studio Modals ----

    private void openStudioModal(String id) {
        switch (id) {
            case "toolbar": openToolbarStudioModal(); break;
            case "clipboard": openClipboardStudioModal(); break;
            case "snippets": openSnippetVaultModal(); break;
            case "shortcuts": openPersonalShortcutsModal(); break;
            case "ime": openImeActionsModal(); break;
            case "profiles": openQuickProfilesModal(); break;
            case "display": openDisplayDimmerModal(); break;
            case "diag": openDiagnosticsModal(); break;
            case "cache": openCacheCleanerModal(); break;
            case "backup": openBackupModal(); break;
            case "about": AuroraAboutDialog.show(host, gboardBrandSpec(), GboardSettings.getActiveFeatureCount(), GboardSettings.getAppliedCount(), isViUi()); break;
            default: break;
        }
    }

    private void openToolbarStudioModal() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(14), dp(20), dp(8));

        TextView tCountLbl = new TextView(host);
        tCountLbl.setText(GboardI18n.t("Toolbar Icons: ", "Số icon thanh công cụ: ") + GboardSettings.getToolbarItemCount());
        box.addView(tCountLbl);

        SeekBar sbCount = new SeekBar(host);
        sbCount.setMax(6); // 4..10
        sbCount.setProgress(GboardSettings.getToolbarItemCount() - 4);
        sbCount.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int p, boolean u) {
                int val = p + 4;
                GboardSettings.setToolbarItemCount(val);
                tCountLbl.setText(GboardI18n.t("Toolbar Icons: ", "Số icon thanh công cụ: ") + val);
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        box.addView(sbCount);

        TextView padLbl = new TextView(host);
        padLbl.setPadding(0, dp(12), 0, 0);
        padLbl.setText(GboardI18n.t("Bottom Chin Padding: ", "Độ cao cằm dưới: ") + GboardSettings.getBottomPaddingPx() + " px");
        box.addView(padLbl);

        SeekBar sbPad = new SeekBar(host);
        sbPad.setMax(80);
        sbPad.setProgress(GboardSettings.getBottomPaddingPx());
        sbPad.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int p, boolean u) {
                GboardSettings.setBottomPaddingPx(p);
                padLbl.setText(GboardI18n.t("Bottom Chin Padding: ", "Độ cao cằm dưới: ") + p + " px");
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        box.addView(sbPad);

        CheckBox hideNav = new CheckBox(host);
        hideNav.setText(GboardI18n.t("Hide System IME Navigation Bar (Android 11+)", "Ẩn thanh điều hướng IME hệ thống (Android 11+)"));
        hideNav.setChecked(GboardSettings.isHideImeNavBar());
        hideNav.setOnCheckedChangeListener((b, c) -> GboardSettings.setHideImeNavBar(c));
        box.addView(hideNav);

        CheckBox hideInc = new CheckBox(host);
        hideInc.setText(GboardI18n.t("Hide Incognito Mask Icon when Forced", "Ẩn icon mặt nạ Ẩn danh khi ép bật"));
        hideInc.setChecked(GboardSettings.isHideIncognitoIcon());
        hideInc.setOnCheckedChangeListener((b, c) -> GboardSettings.setHideIncognitoIcon(c));
        box.addView(hideInc);

        new AlertDialog.Builder(host)
                .setTitle(GboardI18n.t("Toolbar & Inset Studio", "Tùy chỉnh Thanh công cụ & Cằm"))
                .setView(box)
                .setPositiveButton(GboardI18n.t("Done", "Xong"), (d, w) -> rebuildUi())
                .show();
    }

    private void openClipboardStudioModal() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(14), dp(20), dp(8));

        TextView ttlLbl = new TextView(host);
        ttlLbl.setText(GboardI18n.t("Retention Hours: ", "Thời gian lưu (giờ): ") + GboardSettings.getClipboardRetentionHours() + "h");
        box.addView(ttlLbl);
        SeekBar sbTtl = new SeekBar(host);
        sbTtl.setMax(167); // 1..168
        sbTtl.setProgress(GboardSettings.getClipboardRetentionHours() - 1);
        sbTtl.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int p, boolean u) {
                int v = p + 1;
                GboardSettings.setClipboardRetentionHours(v);
                ttlLbl.setText(GboardI18n.t("Retention Hours: ", "Thời gian lưu (giờ): ") + v + "h");
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        box.addView(sbTtl);

        TextView limLbl = new TextView(host);
        limLbl.setPadding(0, dp(10), 0, 0);
        limLbl.setText(GboardI18n.t("Unpinned Clips Limit: ", "Số mục chưa ghim tối đa: ") + GboardSettings.getClipboardUnpinnedLimit());
        box.addView(limLbl);
        SeekBar sbLim = new SeekBar(host);
        sbLim.setMax(190); // 10..200
        sbLim.setProgress(GboardSettings.getClipboardUnpinnedLimit() - 10);
        sbLim.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int p, boolean u) {
                int v = p + 10;
                GboardSettings.setClipboardUnpinnedLimit(v);
                limLbl.setText(GboardI18n.t("Unpinned Clips Limit: ", "Số mục chưa ghim tối đa: ") + v);
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        box.addView(sbLim);

        TextView colLbl = new TextView(host);
        colLbl.setPadding(0, dp(10), 0, 0);
        colLbl.setText(GboardI18n.t("Clipboard Grid Columns: ", "Số cột lưới Clipboard: ") + GboardSettings.getClipboardGridColumns());
        box.addView(colLbl);
        SeekBar sbCol = new SeekBar(host);
        sbCol.setMax(2); // 1..3
        sbCol.setProgress(GboardSettings.getClipboardGridColumns() - 1);
        sbCol.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int p, boolean u) {
                int v = p + 1;
                GboardSettings.setClipboardGridColumns(v);
                colLbl.setText(GboardI18n.t("Clipboard Grid Columns: ", "Số cột lưới Clipboard: ") + v);
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        box.addView(sbCol);

        TextView charLbl = new TextView(host);
        charLbl.setPadding(0, dp(10), 0, 0);
        charLbl.setText(GboardI18n.t("Per-Clip Char Limit: ", "Ký tự tối đa mỗi mục: ") + GboardSettings.getClipboardCharLimitK() + "k");
        box.addView(charLbl);
        SeekBar sbChar = new SeekBar(host);
        sbChar.setMax(95); // 5k..100k
        sbChar.setProgress(GboardSettings.getClipboardCharLimitK() - 5);
        sbChar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int p, boolean u) {
                int v = p + 5;
                GboardSettings.setClipboardCharLimitK(v);
                charLbl.setText(GboardI18n.t("Per-Clip Char Limit: ", "Ký tự tối đa mỗi mục: ") + v + "k");
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        box.addView(sbChar);

        new AlertDialog.Builder(host)
                .setTitle(GboardI18n.t("Clipboard Power Studio", "Cấu hình Siêu Clipboard"))
                .setView(box)
                .setPositiveButton(GboardI18n.t("Done", "Xong"), (d, w) -> rebuildUi())
                .show();
    }

    private void openSnippetVaultModal() {
        List<GboardSnippetVault.Snippet> list = GboardSnippetVault.getSnippets();
        AlertDialog.Builder b = new AlertDialog.Builder(host)
                .setTitle(GboardI18n.t("Offline Snippet Vault (", "Kho mẫu câu ngoại tuyến (") + list.size() + "/" + GboardSnippetVault.MAX_SNIPPETS + ")");
        if (list.isEmpty()) {
            b.setMessage(GboardI18n.t(
                    "No snippets saved yet. Add reusable phrases, templates, or addresses locally (zero cloud sync).",
                    "Chưa có mẫu câu nào. Thêm mẫu tin nhắn, địa chỉ hoặc đoạn văn dùng nhanh 100% cục bộ."));
        } else {
            String[] labels = new String[list.size()];
            for (int i = 0; i < list.size(); i++) {
                GboardSnippetVault.Snippet s = list.get(i);
                String prev = s.text.length() > 64 ? s.text.substring(0, 64) + "…" : s.text;
                labels[i] = s.label + "\n" + prev;
            }
            b.setItems(labels, (d, idx) -> {
                GboardSnippetVault.Snippet sel = list.get(idx);
                new AlertDialog.Builder(host)
                        .setTitle(sel.label)
                        .setMessage(sel.text)
                        .setPositiveButton(GboardI18n.t("Copy", "Sao chép"), (sd, sw) -> {
                            GboardRuntime.copySensitiveToClipboard(host, sel.label, sel.text);
                            Toast.makeText(host, GboardI18n.t("Copied snippet", "Đã sao chép mẫu câu"), Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton(GboardI18n.t("Delete", "Xóa"), (sd, sw) -> {
                            GboardSnippetVault.deleteSnippet(sel.id);
                            rebuildUi();
                        })
                        .setNeutralButton(GboardI18n.t("Close", "Đóng"), null)
                        .show();
            });
        }
        b.setPositiveButton(GboardI18n.t("Add Snippet", "Thêm mẫu"), (d, w) -> showAddSnippetDialog());
        b.setNegativeButton(GboardI18n.t("Close", "Đóng"), null);
        b.show();
    }

    private void showAddSnippetDialog() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(12), dp(20), dp(8));

        EditText lbl = new EditText(host);
        lbl.setHint(GboardI18n.t("Label (e.g. Home Address, Greeting)", "Tên nhãn (VD: Địa chỉ, Lời chào)"));
        lbl.setFilters(new InputFilter[]{new InputFilter.LengthFilter(GboardSnippetVault.MAX_LABEL_LEN)});
        box.addView(lbl);

        EditText txt = new EditText(host);
        txt.setHint(GboardI18n.t("Snippet text…", "Nội dung mẫu câu…"));
        txt.setMinLines(3);
        txt.setFilters(new InputFilter[]{new InputFilter.LengthFilter(GboardSnippetVault.MAX_TEXT_LEN)});
        box.addView(txt);

        new AlertDialog.Builder(host)
                .setTitle(GboardI18n.t("Add Local Snippet", "Thêm mẫu câu cục bộ"))
                .setView(box)
                .setNegativeButton(GboardI18n.t("Cancel", "Hủy"), null)
                .setPositiveButton(GboardI18n.t("Save", "Lưu"), (d, w) -> {
                    String l = lbl.getText() != null ? lbl.getText().toString() : "";
                    String t = txt.getText() != null ? txt.getText().toString() : "";
                    if (GboardSnippetVault.addSnippet(l, t)) {
                        Toast.makeText(host, GboardI18n.t("Snippet saved locally", "Đã lưu mẫu câu cục bộ"), Toast.LENGTH_SHORT).show();
                        rebuildUi();
                    }
                })
                .show();
    }

    private void openImeActionsModal() {
        String[] actions = {
                GboardI18n.t("Enable Gboard in Android Keyboards Settings", "Bật Gboard trong Cài đặt bàn phím Android"),
                GboardI18n.t("Switch Active Keyboard (IME Picker)", "Chọn bàn phím đang dùng (IME Picker)"),
                GboardI18n.t("Restart Gboard Process (Apply Flag Changes)", "Khởi động lại Gboard (Áp dụng cờ mới)")
        };
        new AlertDialog.Builder(host)
                .setTitle(GboardI18n.t("IME Setup & Restart", "Thiết lập Bàn phím & Khởi động lại"))
                .setItems(actions, (d, idx) -> {
                    if (idx == 0) GboardWindowController.openSystemImeSettings(host);
                    else if (idx == 1) GboardWindowController.showInputMethodPicker(host);
                    else if (idx == 2) GboardWindowController.restartGboardProcess(host);
                })
                .setNegativeButton(GboardI18n.t("Close", "Đóng"), null)
                .show();
    }

    private void openQuickProfilesModal() {
        String[] labels = {
                GboardI18n.t("Power Typist (Grammar + Trackpad + 72h Clipboard + Modern Haptics)", "Gõ siêu tốc (Ngữ pháp + Trackpad + Clipboard 72h + Rung mới)"),
                GboardI18n.t("Stealth Privacy (Force Incognito + Zero Telemetry + No Sync)", "Ẩn danh tối đa (Ép Ẩn danh + Chặn Telemetry + Ngắt Sync)"),
                GboardI18n.t("Night AMOLED (Pure Black + Zero Chin + 120Hz + Warm Dimmer)", "Đêm AMOLED (Đen thuần + Xóa cằm + 120Hz + Dịu mắt)")
        };
        AlertDialog.Builder b = new AlertDialog.Builder(host)
                .setTitle(GboardI18n.t("Quick Profiles", "Hồ sơ cấu hình nhanh"))
                .setItems(labels, (d, idx) -> {
                    String pid = idx == 0 ? "power_typist" : (idx == 1 ? "stealth_privacy" : "night_amoled");
                    if (GboardSettings.applyQuickProfile(pid)) {
                        Toast.makeText(host, GboardI18n.t("Profile applied", "Đã áp dụng hồ sơ"), Toast.LENGTH_SHORT).show();
                        rebuildUi();
                        GboardRuntime.refreshActiveWindow();
                    }
                });
        if (GboardSettings.hasProfileUndoSnapshot()) {
            b.setNeutralButton(GboardI18n.t("Undo Last", "Hoàn tác"), (d, w) -> {
                GboardSettings.undoLastQuickProfile();
                rebuildUi();
                GboardRuntime.refreshActiveWindow();
            });
        }
        b.setNegativeButton(GboardI18n.t("Close", "Đóng"), null);
        b.show();
    }

    private void openDisplayDimmerModal() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(14), dp(20), dp(8));

        TextView lbl = new TextView(host);
        lbl.setText(GboardI18n.t("Dimmer Strength: ", "Mức giảm sáng: ") + GboardSettings.getDimmerLevel() + "%");
        box.addView(lbl);

        SeekBar sb = new SeekBar(host);
        sb.setMax(65);
        sb.setProgress(GboardSettings.getDimmerLevel());
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                GboardSettings.setDimmerLevel(p);
                lbl.setText(GboardI18n.t("Dimmer Strength: ", "Mức giảm sáng: ") + p + "%");
                GboardWindowController.applyNightDimmerToDialog(host, GboardSettingsDialog.this);
                GboardRuntime.refreshActiveWindow();
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        box.addView(sb);

        CheckBox warm = new CheckBox(host);
        warm.setText(GboardI18n.t("Warm Amber Tint (Eye Comfort)", "Tông hổ phách ấm (Bảo vệ mắt)"));
        warm.setChecked(GboardSettings.isDimmerWarm());
        warm.setOnCheckedChangeListener((b, c) -> {
            GboardSettings.setDimmerWarm(c);
            GboardWindowController.applyNightDimmerToDialog(host, GboardSettingsDialog.this);
            GboardRuntime.refreshActiveWindow();
        });
        box.addView(warm);

        new AlertDialog.Builder(host)
                .setTitle(GboardI18n.t("OLED Screen Comfort Dimmer", "Lọc dịu mắt OLED"))
                .setView(box)
                .setPositiveButton(GboardI18n.t("Done", "Xong"), (d, w) -> rebuildUi())
                .show();
    }

    private void openDiagnosticsModal() {
        String text = GboardHooks.formatHitStats() + "\n\n--- LOGS ---\n" + GboardLogger.dumpRedactedLogs();
        new AlertDialog.Builder(host)
                .setTitle(GboardI18n.t("Runtime Flag Hits & Logs", "Thống kê cờ & Nhật ký"))
                .setMessage(text)
                .setPositiveButton(GboardI18n.t("Copy", "Sao chép"), (d, w) -> {
                    GboardRuntime.copySensitiveToClipboard(host, "Gboard X0R Diagnostics", text);
                    Toast.makeText(host, GboardI18n.t("Copied redacted diagnostics", "Đã sao chép nhật ký ẩn danh"), Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton(GboardI18n.t("Clear Logs", "Xóa log"), (d, w) -> GboardLogger.clearLogs())
                .setNegativeButton(GboardI18n.t("Close", "Đóng"), null)
                .show();
    }

    private void openCacheCleanerModal() {
        new AlertDialog.Builder(host)
                .setTitle(GboardI18n.t("Safe Cache Cleaner", "Dọn bộ nhớ đệm an toàn"))
                .setMessage(GboardI18n.t(
                        "Clears temporary cache files safely without touching dictionaries, clipboard, or Gboard X0R settings.",
                        "Dọn tệp tạm an toàn, giữ nguyên từ điển, clipboard và cài đặt Gboard X0R."))
                .setPositiveButton(GboardI18n.t("Clean Now", "Dọn ngay"), (d, w) -> {
                    long[] res = GboardWindowController.clearAppCachesSafely(host);
                    String mb = String.format(Locale.US, "%.2f MB", res[0] / (1024.0 * 1024.0));
                    Toast.makeText(host,
                            GboardI18n.t("Freed " + mb + " (" + res[1] + " files)", "Đã giải phóng " + mb + " (" + res[1] + " tệp)"),
                            Toast.LENGTH_LONG).show();
                })
                .setNegativeButton(GboardI18n.t("Cancel", "Hủy"), null)
                .show();
    }

    private void openBackupModal() {
        String[] opts = {
                GboardI18n.t("Export JSON to File (SAF)", "Xuất JSON ra tệp (SAF)"),
                GboardI18n.t("Import JSON from File (SAF)", "Nhập JSON từ tệp (SAF)"),
                GboardI18n.t("Copy JSON to Clipboard", "Sao chép JSON vào Clipboard"),
                GboardI18n.t("Personal Shortcuts JSON Backup / Restore", "Sao lưu / Khôi phục JSON phím tắt"),
                GboardI18n.t("Reset All Toggles to Defaults", "Đặt lại toàn bộ về mặc định")
        };
        new AlertDialog.Builder(host)
                .setTitle(GboardI18n.t("JSON Settings Backup", "Sao lưu cài đặt JSON"))
                .setItems(opts, (d, idx) -> {
                    if (idx == 0 && host instanceof GboardSettingsActivity) {
                        ((GboardSettingsActivity) host).launchSafExportJson();
                    } else if (idx == 1 && host instanceof GboardSettingsActivity) {
                        ((GboardSettingsActivity) host).launchSafImportJson();
                    } else if (idx == 2) {
                        GboardRuntime.copySensitiveToClipboard(host, "Gboard X0R Backup", GboardSettings.exportJson());
                        Toast.makeText(host, GboardI18n.t("Backup JSON copied", "Đã sao chép JSON sao lưu"), Toast.LENGTH_SHORT).show();
                    } else if (idx == 3) {
                        openPersonalShortcutsModal();
                    } else if (idx == 4) {
                        GboardSettings.resetDefaults();
                        rebuildUi();
                        GboardRuntime.refreshActiveWindow();
                    }
                })
                .setNegativeButton(GboardI18n.t("Close", "Đóng"), null)
                .show();
    }

    private void openPersonalShortcutsModal() {
        if (!GboardWaveVHelpers.isLocalShortcutBackupActive()) {
            Toast.makeText(host,
                    GboardI18n.t("Enable 'Local personal text-shortcut JSON backup/restore' first",
                            "Hãy bật tính năng 'Sao lưu phím tắt văn bản JSON cục bộ' trước"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        Map<String, String> map = GboardWaveVHelpers.getPersonalShortcuts();
        List<Map.Entry<String, String>> entries = new ArrayList<>(map.entrySet());
        AlertDialog.Builder b = new AlertDialog.Builder(host)
                .setTitle(GboardI18n.t(
                        "Personal Text Shortcuts (" + entries.size() + ")",
                        "Phím tắt văn bản cá nhân (" + entries.size() + ")"));
        if (entries.isEmpty()) {
            b.setMessage(GboardI18n.t(
                    "No personal text shortcuts stored yet. Add shortcuts or restore from JSON (100% offline).",
                    "Chưa có phím tắt nào. Thêm phím tắt mới hoặc khôi phục từ JSON (100% ngoại tuyến)."));
        } else {
            String[] labels = new String[entries.size()];
            for (int i = 0; i < entries.size(); i++) {
                labels[i] = entries.get(i).getKey() + "  →  " + entries.get(i).getValue();
            }
            b.setItems(labels, (d, idx) -> {
                Map.Entry<String, String> sel = entries.get(idx);
                new AlertDialog.Builder(host)
                        .setTitle(sel.getKey())
                        .setMessage(sel.getValue())
                        .setPositiveButton(GboardI18n.t("Copy Phrase", "Chép cụm từ"), (sd, sw) -> {
                            GboardRuntime.copySensitiveToClipboard(host, sel.getKey(), sel.getValue());
                            Toast.makeText(host, GboardI18n.t("Copied phrase", "Đã sao chép cụm từ"), Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton(GboardI18n.t("Delete", "Xóa"), (sd, sw) -> {
                            if (GboardWaveVHelpers.removePersonalShortcut(sel.getKey())) {
                                Toast.makeText(host, GboardI18n.t("Shortcut deleted", "Đã xóa phím tắt"), Toast.LENGTH_SHORT).show();
                                rebuildUi();
                            }
                        })
                        .setNeutralButton(GboardI18n.t("Close", "Đóng"), null)
                        .show();
            });
        }
        b.setPositiveButton(GboardI18n.t("Add Shortcut", "Thêm mới"), (d, w) -> showAddPersonalShortcutDialog());
        b.setNeutralButton(GboardI18n.t("Export / Import JSON", "Xuất / Nhập JSON"), (d, w) -> showShortcutsJsonIoDialog());
        b.setNegativeButton(GboardI18n.t("Close", "Đóng"), null);
        b.show();
    }

    private void showAddPersonalShortcutDialog() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(12), dp(20), dp(8));

        EditText keyEt = new EditText(host);
        keyEt.setHint(GboardI18n.t("Shortcut (e.g. addr, sig)", "Phím tắt (vd: addr, sig)"));
        keyEt.setSingleLine(true);
        keyEt.setFilters(new InputFilter[]{new InputFilter.LengthFilter(32)});
        box.addView(keyEt);

        EditText phraseEt = new EditText(host);
        phraseEt.setHint(GboardI18n.t("Expanded phrase…", "Cụm từ mở rộng…"));
        phraseEt.setMinLines(2);
        phraseEt.setFilters(new InputFilter[]{new InputFilter.LengthFilter(600)});
        box.addView(phraseEt);

        new AlertDialog.Builder(host)
                .setTitle(GboardI18n.t("New Personal Shortcut", "Thêm phím tắt cá nhân"))
                .setView(box)
                .setNegativeButton(GboardI18n.t("Cancel", "Hủy"), null)
                .setPositiveButton(GboardI18n.t("Save", "Lưu"), (d, w) -> {
                    if (GboardWaveVHelpers.addPersonalShortcut(
                            keyEt.getText().toString(), phraseEt.getText().toString())) {
                        Toast.makeText(host, GboardI18n.t("Shortcut saved", "Đã lưu phím tắt"), Toast.LENGTH_SHORT).show();
                        rebuildUi();
                    } else {
                        Toast.makeText(host, GboardI18n.t("Invalid shortcut or phrase", "Phím tắt hoặc cụm từ không hợp lệ"), Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showShortcutsJsonIoDialog() {
        String[] opts = {
                GboardI18n.t("Export & Copy Shortcuts JSON", "Xuất & Sao chép JSON phím tắt"),
                GboardI18n.t("Paste & Restore Shortcuts JSON", "Dán & Khôi phục JSON phím tắt")
        };
        new AlertDialog.Builder(host)
                .setTitle(GboardI18n.t("Shortcuts JSON Backup / Restore", "Sao lưu / Khôi phục JSON phím tắt"))
                .setItems(opts, (d, which) -> {
                    if (which == 0) {
                        String json = GboardWaveVHelpers.exportShortcutsJson();
                        GboardRuntime.copySensitiveToClipboard(host, "Gboard X0R Shortcuts JSON", json);
                        Toast.makeText(host, GboardI18n.t("Copied shortcuts JSON", "Đã sao chép JSON phím tắt"), Toast.LENGTH_SHORT).show();
                    } else {
                        EditText jsonEt = new EditText(host);
                        jsonEt.setHint("{\"schema\":\"zaxor-gboard-shortcuts-v1\",\"shortcuts\":{...}}");
                        jsonEt.setMinLines(4);
                        jsonEt.setFilters(new InputFilter[]{new InputFilter.LengthFilter(65536)});
                        new AlertDialog.Builder(host)
                                .setTitle(GboardI18n.t("Restore Shortcuts JSON", "Khôi phục JSON phím tắt"))
                                .setView(jsonEt)
                                .setNegativeButton(GboardI18n.t("Cancel", "Hủy"), null)
                                .setPositiveButton(GboardI18n.t("Import", "Khôi phục"), (sd, sw) -> {
                                    String raw = jsonEt.getText() != null ? jsonEt.getText().toString() : "";
                                    boolean ok = GboardWaveVHelpers.importShortcutsJson(raw);
                                    Toast.makeText(host,
                                            ok ? GboardI18n.t("Shortcuts restored", "Đã khôi phục phím tắt")
                                                    : GboardI18n.t("Invalid shortcuts JSON", "JSON phím tắt không hợp lệ"),
                                            Toast.LENGTH_SHORT).show();
                                    if (ok) rebuildUi();
                                })
                                .show();
                    }
                })
                .setNegativeButton(GboardI18n.t("Close", "Đóng"), null)
                .show();
    }

    private LinearLayout makeCard(int tintColor, int strokeColor) {
        LinearLayout card = new LinearLayout(host);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(host, aurora, false, false, strokeColor));
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        card.setLayoutParams(lp);
        return card;
    }

    private TextView buildSectionLabel(String text) {
        TextView tv = new TextView(host);
        tv.setText(text);
        tv.setTextColor(AuroraTokens.ensureReadableInk(aurora.accentInk, aurora.bgTop, 4.8));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(4), dp(10), dp(4), dp(6));
        return tv;
    }

    private int dp(int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, host.getResources().getDisplayMetrics()));
    }
}
