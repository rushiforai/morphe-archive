// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderSettingsDialog.java
// Java / Android API 26+ / Trilingual (EN/VI/TR) Obsidian-Flame Control Hub for Tinder X0R

package app.zaxor.extension.tinder;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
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
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.zaxor.aurora.AuroraAboutDialog;
import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

@SuppressWarnings("unused")
public final class TinderSettingsDialog extends Dialog {

    private static final int ACCENT_FLAME = Color.parseColor("#FE3C72");
    private static final int ACCENT_CORAL = Color.parseColor("#FF655B");
    private static final int ACCENT_GOLD = Color.parseColor("#FFD700");

    private final Activity host;
    private AuroraConfig auroraConfig;
    private AuroraTokens.AuroraPalette aurora;
    private LinearLayout rootContainer;
    private LinearLayout featureListContainer;
    private LinearLayout heroHolder;
    private FrameLayout chipStripHolder;
    private EditText searchInput;

    private String searchQuery = "";
    private String activeFilter = "ALL"; // ALL, ACTIVE, INACTIVE, FAVORITES, RECENTS, or Section.name()

    public TinderSettingsDialog(Activity activity) {
        super(activity, android.R.style.Theme_Material_NoActionBar);
        this.host = activity;
    }

    private AuroraTokens.BrandSpec tinderBrandSpec() {
        return new AuroraTokens.BrandSpec(
                "Tinder X0R",
                "Next-Gen Swipe & Privacy Suite",
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(host),
                ACCENT_FLAME,
                ACCENT_CORAL,
                ACCENT_GOLD,
                "https://github.com/K4Z3X0R/kazexor-patches",
                new String[]{
                        "Aurora X0R v3.6 UI Engine (14 Themes, 0.25× AGSL, Bento Ring Gauge, 80 Languages + 8 RTL & 120Hz)",
                        "47 non-root patches for Tinder 17.46.1 / 17.45.0 with GmsCore/MicroG-RE Google Sign-In, Login Guide, Bio Copy, Session Break Timer, Swipe Stats, Match Notes, Openers, Focus Guard & App Lock",
                        "Honest Client-Side Boundary: server-validated Gold/Platinum, blurred Likes You, and GMS Google OAuth remain strictly server-side",
                        "GPL-3.0 credits: WaggBR, Kirby1997, AWTMODS, MorpheApp & SysAdminDoc"
                }
        );
    }

    private boolean isViUi() {
        return TinderI18n.isVietnamese();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, tinderBrandSpec());
        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(aurora.bgTop));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
            TinderAppLock.secureDialog(this);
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
        aurora = AuroraTokens.resolve(host, auroraConfig, tinderBrandSpec());
        AuroraComponents.registerSecureHost(host,
                TinderAppLock.isLockEnabled() || TinderSettings.isFeatureToggledOn(TinderPatchFeature.PRIVACY_RECENTS_SHIELD));
        Window w = getWindow();
        if (w != null) {
            AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
            TinderAppLock.secureDialog(this);
        }
        if (AuroraConfig.hasLanguageModeStored(host)) {
            String globalLang = AuroraConfig.getLanguageMode(host);
            if (!globalLang.equals(TinderSettings.getLanguage())) {
                TinderSettings.setLanguage(globalLang);
            }
        }
        app.zaxor.aurora.AuroraI18n.applyLayoutDirection(rootContainer,
                app.zaxor.aurora.AuroraI18n.resolveForAurora(host, TinderI18n.isVietnamese()));
        rootContainer.setBackground(AuroraGraphics.makeCanvasBackground(aurora));
        rootContainer.removeAllViews();

        // 1. Scrollable Aurora X0R Body (Hero inside scroll for smooth 120Hz full-screen canvas)
        ScrollView scroll = new ScrollView(host);
        scroll.setFillViewport(true);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        LinearLayout body = new LinearLayout(host);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(14);
        body.setPadding(pad, dp(10), pad, dp(28));
        scroll.addView(body, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 1a. Living Aurora Hero Control Center
        heroHolder = new LinearLayout(host);
        heroHolder.setOrientation(LinearLayout.VERTICAL);
        rebuildHeroDashboard();
        LinearLayout.LayoutParams hhLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hhLp.bottomMargin = dp(10);
        body.addView(heroHolder, hhLp);

        // 2a. CrashGuard Safe Mode Banner (if active)
        if (TinderLogger.isSafeModeActive()) {
            body.addView(buildSafeModeBanner());
        }

        // 2b. Master Pause Card
        body.addView(buildMasterPauseCard());

        // 2c. Quick Studios Grid (2x4 Frosted Bento)
        body.addView(buildSectionLabel(TinderI18n.t("Quick Studios & Tools", "Công cụ & Tiện ích nhanh")));
        body.addView(buildQuickStudiosGrid());

        // 2d. Frosted Search Bar
        body.addView(buildSearchBar());

        // 2e. Smart + Category Filter Chips (non-destructive container preserves search focus & IME)
        chipStripHolder = new FrameLayout(host);
        refreshCategoryChips();
        body.addView(chipStripHolder, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 2f. Feature Toggle List
        featureListContainer = new LinearLayout(host);
        featureListContainer.setOrientation(LinearLayout.VERTICAL);
        body.addView(featureListContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        renderFeatureList();

        rootContainer.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TinderWindowController.applyNightDimmerToDialog(host, this);
    }

    private void rebuildHeroDashboard() {
        if (heroHolder == null) return;
        heroHolder.removeAllViews();
        int active = TinderSettings.getActiveFeatureCount();
        int applied = TinderSettings.getAppliedCount();
        View hero = AuroraHubChrome.buildHeroDashboard(
                host, tinderBrandSpec(), auroraConfig, aurora,
                active, applied, isViUi(), this::rebuildUi, this::dismiss);
        heroHolder.addView(hero, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private String currentLangLabel() {
        return app.zaxor.aurora.AuroraI18n.chipLabel(TinderSettings.getLanguage());
    }

    private void updateHeaderBadgeText() {
        rebuildHeroDashboard();
    }

    private View buildSafeModeBanner() {
        LinearLayout card = makeCard(aurora.danger, aurora.danger);
        TextView msg = new TextView(host);
        msg.setText(TinderI18n.t(
                "CrashGuard Safe Mode is active due to repeated crashes. Non-security hooks are paused.",
                "Chế độ An toàn CrashGuard đang bật sau nhiều lần văng app. Các hook thường đang tạm dừng."));
        msg.setTextColor(aurora.textPrimary);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        card.addView(msg);

        TextView clearBtn = AuroraComponents.makeButton(host, aurora,
                TinderI18n.t("Exit Safe Mode", "Thoát Chế độ An toàn"), 2, v -> {
                    TinderLogger.clearSafeMode();
                    rebuildUi();
                    TinderRuntime.refreshActiveWindow();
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
        title.setText(TinderI18n.t("Master Pause (Bypass non-security hooks)", "Tạm dừng toàn bộ (Trừ khóa bảo mật)"));
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(title);

        TextView desc = new TextView(host);
        desc.setText(TinderI18n.t(
                "Temporarily restore stock Tinder behavior without losing your toggles. App Lock stays active.",
                "Tạm trả về hành vi Tinder gốc mà không mất cài đặt. Khóa ứng dụng vẫn được bảo vệ."));
        desc.setTextColor(aurora.textSecondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        desc.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        desc.setPaddingRelative(0, dp(2), dp(8), 0);
        texts.addView(desc);

        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, TinderSettings.isMasterPaused());
        sw.setOnCheckedChangeListener((btn, checked) -> {
            if (TinderAppLock.isLockEnabled()) {
                sw.setCheckedImmediate(!checked);
                TinderAppLock.confirmSensitiveChange(host, () -> {
                    sw.setCheckedImmediate(checked);
                    TinderSettings.setMasterPaused(checked);
                    rebuildUi();
                    TinderRuntime.refreshActiveWindow();
                });
                return;
            }
            TinderSettings.setMasterPaused(checked);
            updateHeaderBadgeText();
            TinderRuntime.refreshActiveWindow();
        });
        bindSingleStopSwitch(card, sw);
        card.addView(sw);
        return card;
    }

    private void bindSingleStopSwitch(View tapArea, AuroraComponents.AuroraSwitch sw) {
        sw.setClickable(false);
        sw.setFocusable(false);
        sw.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        tapArea.setClickable(true);
        tapArea.setFocusable(true);
        tapArea.setMinimumHeight(dp(48));
        tapArea.setOnClickListener(v -> sw.toggle());
        tapArea.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View hostView, android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(hostView, info);
                info.setClassName("android.widget.Switch");
                info.setCheckable(true);
                info.setChecked(sw.isChecked());
            }
        });
    }

    private View buildQuickStudiosGrid() {
        LinearLayout grid = new LinearLayout(host);
        grid.setOrientation(LinearLayout.VERTICAL);

        int todaySwipes = TinderSwipeStats.getTodayLikes()
                + TinderSwipeStats.getTodayPasses()
                + TinderSwipeStats.getTodaySuperLikes();
        int swipeLimit = TinderVaultStore.getEffectiveDailySwipeLimit();
        int notesCount = TinderVaultStore.getNotes().size();
        int safetyCount = TinderWaveVController.getSafetyChecklist().size();
        int openersCount = TinderVaultStore.getBuiltInOpeners(isViUi()).size()
                + TinderVaultStore.getCustomOpeners().size();
        String orientSummary = orientationModeLabel(TinderSettings.getOrientationMode());

        String[][] items = {
                {"stats", TinderI18n.t("Swipe Stats", "Thống kê quẹt"),
                        TinderI18n.t("Likes & blocks", "Lượt quẹt & chặn")},
                {"notes", TinderI18n.t("Match Notes", "Sổ ghi chú"),
                        TinderI18n.t(notesCount + " saved offline", notesCount + " ghi chú cục bộ")},
                {"safety", TinderI18n.t("Date Safety", "An toàn hẹn hò"),
                        TinderI18n.t(safetyCount + " checklist items", safetyCount + " mục kiểm tra")},
                {"openers", TinderI18n.t("Icebreakers", "Câu mở đầu"),
                        TinderI18n.t(openersCount + " openers", openersCount + " mẫu sẵn")},
                {"guard", TinderI18n.t("Swipe Guard", "Giới hạn quẹt"),
                        todaySwipes + " / " + swipeLimit + TinderI18n.t(" today", " hôm nay")},
                {"profiles", TinderI18n.t("Quick Profiles", "Hồ sơ nhanh"),
                        TinderI18n.t("1-tap + Undo", "1 chạm + Hoàn tác")},
                {"display", TinderI18n.t("OLED Dimmer", "Màn hình đêm"),
                        TinderI18n.t(TinderSettings.getDimmerLevel() + "% tint", "Giảm sáng " + TinderSettings.getDimmerLevel() + "%")},
                {"orient", TinderI18n.t("Orientation", "Hướng xoay"),
                        orientSummary},
                {"applock", TinderI18n.t("App Lock & PIN", "Khóa & Mã PIN"),
                        TinderAppLock.hasPinConfigured()
                                ? TinderI18n.t("PIN configured", "Đã đặt mã PIN")
                                : TinderI18n.t("Biometric / PIN", "Vân tay / PIN")},
                {"diag", TinderI18n.t("Diagnostics", "Chẩn đoán"),
                        TinderI18n.t("Hits & logs", "Hook & nhật ký")},
                {"cache", TinderI18n.t("Cache Cleaner", "Dọn bộ nhớ đệm"),
                        TinderI18n.t("Safe cleanup", "Dọn an toàn")},
                {"backup", TinderI18n.t("JSON Backup", "Sao lưu JSON"),
                        TinderI18n.t("Export / Import", "Xuất / Nhập")},
                {"login_guide", TinderI18n.t("Login Guide", "Hướng dẫn đăng nhập"),
                        TinderI18n.t("Phone / Email OTP", "SĐT / Email OTP")},
                {"bio_copy", TinderI18n.t("Copy Card Bio", "Chép tiểu sử thẻ"),
                        TinderI18n.t("1-tap profile text", "Chép nhanh 1 chạm")},
                {"about", TinderI18n.t("About & GPL", "Thông tin & GPL"),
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
        int applied = TinderSettings.getAppliedCount();
        LinearLayout bar = AuroraComponents.makeSearchBar(
                host, aurora,
                TinderI18n.t("Search " + applied + " features…", "Tìm " + applied + " tính năng…"),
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
        if (found instanceof EditText) {
            searchInput = (EditText) found;
        }
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        barLp.setMarginEnd(dp(8));
        row.addView(bar, barLp);

        TextView langChip = AuroraComponents.makeChip(host, aurora,
                "Aa " + currentLangLabel(), false, aurora.accentSecondary, v ->
                        app.zaxor.aurora.AuroraLanguagePickerDialog.show(host, tinderBrandSpec(), TinderSettings.getLanguage(), chosen -> {
                            TinderSettings.setLanguage(chosen);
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
        chipStripHolder.addView(buildCategoryChips());
    }

    private View buildCategoryChips() {
        HorizontalScrollView hsv = new HorizontalScrollView(host);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setHorizontalFadingEdgeEnabled(true);
        hsv.setFadingEdgeLength(dp(18));

        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(2), 0, dp(10));

        addChip(row, TinderI18n.t("All", "Tất cả"), "ALL", aurora.accent);
        addChip(row, TinderI18n.t("Active", "Đang bật"), "ACTIVE", aurora.success);
        addChip(row, TinderI18n.t("Inactive", "Đang tắt"), "INACTIVE", aurora.accentSecondary);
        addChip(row, TinderI18n.t("★ Favorites", "★ Yêu thích"), "FAVORITES", 0xFFF59E0B);
        addChip(row, TinderI18n.t("◷ Recent", "◷ Gần đây"), "RECENTS", aurora.accentTertiary);
        for (TinderPatchFeature.Section sec : TinderPatchFeature.Section.values()) {
            addChip(row, sec.title(), sec.name(), aurora.accent);
        }

        hsv.addView(row);
        return hsv;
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
        String folded = TinderI18n.foldForSearch(searchQuery);
        Set<String> favs = "FAVORITES".equals(activeFilter) ? AuroraConfig.getFavorites(host) : null;
        List<String> recents = "RECENTS".equals(activeFilter) ? AuroraConfig.getRecents(host) : null;
        boolean isSmart = "ALL".equals(activeFilter) || "ACTIVE".equals(activeFilter)
                || "INACTIVE".equals(activeFilter) || "FAVORITES".equals(activeFilter)
                || "RECENTS".equals(activeFilter);
        int shown = 0;

        for (TinderPatchFeature.Section sec : TinderPatchFeature.Section.values()) {
            if (!isSmart && !sec.name().equals(activeFilter)) continue;
            boolean headerAdded = false;
            for (TinderPatchFeature f : TinderPatchFeature.values()) {
                if (f.section != sec) continue;
                if (!TinderSettings.isApplied(f)) continue;
                String fid = "td_" + f.featureId;
                boolean isOn = f.isBuildTimeOnly() || TinderSettings.isFeatureToggledOn(f);
                if ("ACTIVE".equals(activeFilter) && !isOn) continue;
                if ("INACTIVE".equals(activeFilter) && isOn) continue;
                if ("FAVORITES".equals(activeFilter) && (favs == null || !favs.contains(fid))) continue;
                if ("RECENTS".equals(activeFilter) && (recents == null || !recents.contains(fid))) continue;
                if (!TinderI18n.matchesQuery(folded, f.titleEn, f.titleVi, f.descEn, f.descVi, f.featureId)) {
                    continue;
                }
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
            empty.setText(TinderI18n.t("No matching features found.", "Không tìm thấy tính năng phù hợp."));
            empty.setTextColor(aurora.textSecondary);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(24), 0, dp(24));
            featureListContainer.addView(empty);
        }
    }

    private View buildFeatureRow(TinderPatchFeature f) {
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
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        texts.addView(title);

        TextView desc = new TextView(host);
        desc.setText(f.description());
        desc.setTextColor(aurora.textSecondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        desc.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        desc.setPaddingRelative(0, dp(2), dp(8), 0);
        texts.addView(desc);

        final String fid = "td_" + f.featureId;
        View star = AuroraHubChrome.makeFavoriteStarButton(host, aurora, fid, () -> {
            if ("FAVORITES".equals(activeFilter)) {
                renderFeatureList();
            }
        });
        LinearLayout.LayoutParams starLp = new LinearLayout.LayoutParams(dp(48), dp(48));
        starLp.setMarginEnd(dp(4));

        if (f.isBuildTimeOnly()) {
            card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            card.addView(star, starLp);
            TextView tag = new TextView(host);
            tag.setText(TinderI18n.t("APPLIED", "ĐÃ VÁ"));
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
            LinearLayout switchArea = new LinearLayout(host);
            switchArea.setOrientation(LinearLayout.HORIZONTAL);
            switchArea.setGravity(Gravity.CENTER_VERTICAL);
            switchArea.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            final AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, TinderSettings.isFeatureToggledOn(f));
            sw.setOnCheckedChangeListener((btn, checked) -> {
                AuroraConfig.recordRecent(host, fid);
                if (f == TinderPatchFeature.BIOMETRIC_APP_LOCK) {
                    if (checked) {
                        if (!TinderAppLock.canAuthenticate(host)) {
                            sw.setCheckedImmediate(false);
                            Toast.makeText(host,
                                    TinderI18n.t("Configure a PIN or device lock first",
                                            "Hãy đặt mã PIN hoặc khóa màn hình trước khi bật"),
                                    Toast.LENGTH_LONG).show();
                            openAppLockModal();
                            return;
                        }
                        TinderSettings.setFeatureEnabled(f, true);
                        TinderAppLock.markSessionUnlocked();
                        AuroraComponents.registerSecureHost(host, true);
                        updateHeaderBadgeText();
                        TinderRuntime.refreshActiveWindow();
                    } else {
                        sw.setCheckedImmediate(true);
                        TinderAppLock.confirmSensitiveChange(host, () -> {
                            sw.setCheckedImmediate(false);
                            TinderSettings.setFeatureEnabled(f, false);
                            rebuildUi();
                            TinderRuntime.refreshActiveWindow();
                        });
                    }
                    return;
                }
                if (f == TinderPatchFeature.PRIVACY_RECENTS_SHIELD && !checked && TinderAppLock.isLockEnabled()) {
                    sw.setCheckedImmediate(true);
                    TinderAppLock.confirmSensitiveChange(host, () -> {
                        sw.setCheckedImmediate(false);
                        TinderSettings.setFeatureEnabled(f, false);
                        rebuildUi();
                        TinderRuntime.refreshActiveWindow();
                    });
                    return;
                }
                TinderSettings.setFeatureEnabled(f, checked);
                if (f == TinderPatchFeature.PRIVACY_RECENTS_SHIELD) {
                    AuroraComponents.registerSecureHost(host, TinderAppLock.isLockEnabled() || checked);
                }
                updateHeaderBadgeText();
                TinderRuntime.refreshActiveWindow();
            });
            bindSingleStopSwitch(switchArea, sw);
            switchArea.addView(sw);
            card.addView(star, starLp);
            card.addView(switchArea, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        return card;
    }

    // ---- 12 Interactive Studio Modals ----

    private String orientationModeLabel(int mode) {
        if (mode == TinderSettings.ORIENT_SENSOR_PORTRAIT) {
            return TinderI18n.t("Sensor Portrait", "Dọc linh hoạt");
        }
        if (mode == TinderSettings.ORIENT_FULL_SENSOR) {
            return TinderI18n.t("Full Sensor", "Xoay tự do");
        }
        return TinderI18n.t("Portrait Lock", "Khóa dọc");
    }

    private void openStudioModal(String id) {
        switch (id) {
            case "stats": openSwipeStatsModal(); break;
            case "notes": openMatchNotesVaultModal(); break;
            case "safety": TinderWaveVController.openSafetyChecklistDialog(host); break;
            case "openers": openIcebreakersModal(); break;
            case "guard": openSwipeGuardModal(); break;
            case "profiles": openQuickProfilesModal(); break;
            case "display": openDisplayDimmerModal(); break;
            case "orient": openOrientationLockModal(); break;
            case "applock": openAppLockModal(); break;
            case "diag": openDiagnosticsModal(); break;
            case "cache": openCacheCleanerModal(); break;
            case "backup": openBackupModal(); break;
            case "login_guide": TinderWindowController.openLoginCompatibilityDialog(host); break;
            case "bio_copy":
                boolean copiedBio = TinderWindowController.copyVisibleProfileBio(host);
                Toast.makeText(host,
                        copiedBio ? TinderI18n.t("Copied visible profile bio to clipboard", "Đã sao chép tiểu sử hồ sơ")
                                : TinderI18n.t("Open a Tinder profile card first", "Hãy mở một thẻ hồ sơ Tinder trước"),
                        Toast.LENGTH_SHORT).show();
                break;
            case "about": openAboutModal(); break;
            default: break;
        }
    }

    private void openMatchNotesVaultModal() {
        List<TinderVaultStore.MatchNote> notes = TinderVaultStore.getNotes();
        AlertDialog.Builder b = new AlertDialog.Builder(host)
                .setTitle(TinderI18n.t(
                        "Match Notes Vault (" + notes.size() + "/" + TinderVaultStore.MAX_NOTES + ")",
                        "Sổ ghi chú tương hợp (" + notes.size() + "/" + TinderVaultStore.MAX_NOTES + ")"));
        if (notes.isEmpty()) {
            b.setMessage(TinderI18n.t(
                    "No private match notes yet. Tap 'Add Note' to save offline reminders (100% local, zero cloud sync).",
                    "Chưa có ghi chú nào. Bấm 'Thêm ghi chú' để lưu nhắc việc riêng tư (100% cục bộ, không đồng bộ đám mây)."));
        } else {
            String[] items = new String[notes.size()];
            for (int i = 0; i < notes.size(); i++) {
                TinderVaultStore.MatchNote n = notes.get(i);
                String preview = n.body.length() > 72 ? n.body.substring(0, 72) + "…" : n.body;
                items[i] = "[" + n.tag + "] " + n.name + (preview.isEmpty() ? "" : "\n" + preview);
            }
            b.setItems(items, (dlg, idx) -> showMatchNoteDetailDialog(notes.get(idx)));
        }
        b.setPositiveButton(TinderI18n.t("Add Note", "Thêm ghi chú"), (dlg, w) -> showAddMatchNoteDialog());
        if (!notes.isEmpty()) {
            b.setNeutralButton(TinderI18n.t("Clear All", "Xóa tất cả"), (dlg, w) -> {
                TinderVaultStore.clearNotes();
                Toast.makeText(host, TinderI18n.t("All notes cleared", "Đã xóa toàn bộ ghi chú"), Toast.LENGTH_SHORT).show();
                rebuildUi();
            });
        }
        b.setNegativeButton(TinderI18n.t("Close", "Đóng"), null);
        AlertDialog d = b.create();
        TinderAppLock.secureDialog(d);
        TinderAppLock.trackOwnedDialog(d);
        d.show();
    }

    private void showMatchNoteDetailDialog(TinderVaultStore.MatchNote note) {
        String full = "[" + note.tag + "] " + note.name + "\n\n"
                + (note.body.isEmpty() ? TinderI18n.t("(No details)", "(Không có nội dung)") : note.body);
        AlertDialog d = new AlertDialog.Builder(host)
                .setTitle(note.name)
                .setMessage(full)
                .setNeutralButton(TinderI18n.t("Copy", "Sao chép"), (dlg, w) -> {
                    boolean ok = TinderRuntime.copySensitiveToClipboard(host, "Tinder X0R Note", full);
                    Toast.makeText(host,
                            ok ? TinderI18n.t("Copied note", "Đã sao chép ghi chú")
                                    : TinderI18n.t("Copy failed", "Sao chép thất bại"),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(TinderI18n.t("Delete", "Xóa"), (dlg, w) -> {
                    TinderVaultStore.deleteNote(note.id);
                    Toast.makeText(host, TinderI18n.t("Note deleted", "Đã xóa ghi chú"), Toast.LENGTH_SHORT).show();
                    rebuildUi();
                })
                .setPositiveButton(TinderI18n.t("Close", "Đóng"), null)
                .create();
        TinderAppLock.secureDialog(d);
        TinderAppLock.trackOwnedDialog(d);
        d.show();
    }

    private void showAddMatchNoteDialog() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(12), dp(20), dp(8));

        TextView nameLbl = new TextView(host);
        nameLbl.setText(TinderI18n.t("Match name (required)", "Tên tương hợp (bắt buộc)"));
        box.addView(nameLbl);
        EditText nameEt = new EditText(host);
        int nameId = View.generateViewId();
        nameEt.setId(nameId);
        nameLbl.setLabelFor(nameId);
        nameEt.setMinHeight(dp(48));
        nameEt.setHint(TinderI18n.t("Match name (required)", "Tên tương hợp (bắt buộc)"));
        nameEt.setFilters(new InputFilter[]{new InputFilter.LengthFilter(TinderVaultStore.MAX_NAME_LEN)});
        box.addView(nameEt);

        TextView tagLbl = new TextView(host);
        tagLbl.setText(TinderI18n.t("Tag", "Thẻ"));
        tagLbl.setPadding(0, dp(8), 0, 0);
        box.addView(tagLbl);
        EditText tagEt = new EditText(host);
        int tagId = View.generateViewId();
        tagEt.setId(tagId);
        tagLbl.setLabelFor(tagId);
        tagEt.setMinHeight(dp(48));
        tagEt.setHint(TinderI18n.t("Tag (e.g. Coffee, Music, VIP)", "Thẻ (VD: Cà phê, Âm nhạc, VIP)"));
        tagEt.setFilters(new InputFilter[]{new InputFilter.LengthFilter(TinderVaultStore.MAX_TAG_LEN)});
        box.addView(tagEt);

        TextView bodyLbl = new TextView(host);
        bodyLbl.setText(TinderI18n.t("Private offline reminder", "Ghi chú riêng tư ngoại tuyến"));
        bodyLbl.setPadding(0, dp(8), 0, 0);
        box.addView(bodyLbl);
        EditText bodyEt = new EditText(host);
        int bodyId = View.generateViewId();
        bodyEt.setId(bodyId);
        bodyLbl.setLabelFor(bodyId);
        bodyEt.setMinHeight(dp(48));
        bodyEt.setHint(TinderI18n.t("Private offline reminder…", "Ghi chú riêng tư ngoại tuyến…"));
        bodyEt.setMinLines(3);
        bodyEt.setFilters(new InputFilter[]{new InputFilter.LengthFilter(TinderVaultStore.MAX_NOTE_LEN)});
        box.addView(bodyEt);

        AlertDialog d = new AlertDialog.Builder(host)
                .setTitle(TinderI18n.t("New Private Match Note", "Thêm ghi chú mới"))
                .setView(box)
                .setNegativeButton(TinderI18n.t("Cancel", "Hủy"), null)
                .setPositiveButton(TinderI18n.t("Save", "Lưu"), null)
                .create();
        d.setOnShowListener(sd -> d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = nameEt.getText() != null ? nameEt.getText().toString().trim() : "";
            String tag = tagEt.getText() != null ? tagEt.getText().toString() : "";
            String body = bodyEt.getText() != null ? bodyEt.getText().toString() : "";
            if (name.isEmpty()) {
                nameEt.setError(TinderI18n.t("Enter a match name first", "Hãy nhập tên tương hợp"));
                nameEt.requestFocus();
                return;
            }
            if (TinderVaultStore.addNote(name, tag, body)) {
                Toast.makeText(host, TinderI18n.t("Note saved locally", "Đã lưu ghi chú cục bộ"), Toast.LENGTH_SHORT).show();
                d.dismiss();
                rebuildUi();
            }
        }));
        TinderAppLock.secureDialog(d);
        TinderAppLock.trackOwnedDialog(d);
        if (d.getWindow() != null) {
            app.zaxor.aurora.AuroraI18n.applyLayoutDirection(d.getWindow().getDecorView(),
                    app.zaxor.aurora.AuroraI18n.resolveEffective(TinderSettings.getLanguage()));
        }
        d.show();
    }

    private void openIcebreakersModal() {
        List<String> custom = TinderVaultStore.getCustomOpeners();
        List<String> builtIn = TinderVaultStore.getBuiltInOpeners(isViUi());
        final int customCount = custom.size();
        String[] labels = new String[customCount + builtIn.size()];
        for (int i = 0; i < customCount; i++) {
            labels[i] = "★ " + custom.get(i);
        }
        for (int i = 0; i < builtIn.size(); i++) {
            labels[customCount + i] = builtIn.get(i);
        }

        AlertDialog d = new AlertDialog.Builder(host)
                .setTitle(TinderI18n.t("Icebreaker & Opener Studio", "Kho câu mở đầu 1 chạm"))
                .setItems(labels, (dlg, idx) -> {
                    String text = idx < customCount ? custom.get(idx) : builtIn.get(idx - customCount);
                    if (idx < customCount) {
                        AlertDialog sub = new AlertDialog.Builder(host)
                                .setTitle(TinderI18n.t("Custom Opener", "Câu mở đầu tự tạo"))
                                .setMessage(text)
                                .setPositiveButton(TinderI18n.t("Copy", "Sao chép"), (sd, sw) -> {
                                    boolean ok = TinderRuntime.copySensitiveToClipboard(host, "Tinder X0R Opener", text);
                                    Toast.makeText(host,
                                            ok ? TinderI18n.t("Copied opener", "Đã sao chép câu mở đầu")
                                                    : TinderI18n.t("Copy failed", "Sao chép thất bại"),
                                            Toast.LENGTH_SHORT).show();
                                })
                                .setNegativeButton(TinderI18n.t("Delete", "Xóa"), (sd, sw) -> {
                                    TinderVaultStore.removeCustomOpener(idx);
                                    rebuildUi();
                                })
                                .create();
                        TinderAppLock.secureDialog(sub);
                        TinderAppLock.trackOwnedDialog(sub);
                        sub.show();
                    } else {
                        boolean ok = TinderRuntime.copySensitiveToClipboard(host, "Tinder X0R Opener", text);
                        Toast.makeText(host,
                                ok ? TinderI18n.t("Copied opener to clipboard", "Đã sao chép câu mở đầu")
                                        : TinderI18n.t("Copy failed", "Sao chép thất bại"),
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNeutralButton(TinderI18n.t("Add Custom", "Thêm mẫu riêng"), (dlg, w) -> showAddOpenerDialog())
                .setPositiveButton(TinderI18n.t("Close", "Đóng"), null)
                .create();
        TinderAppLock.secureDialog(d);
        TinderAppLock.trackOwnedDialog(d);
        d.show();
    }

    private void showAddOpenerDialog() {
        EditText input = new EditText(host);
        input.setHint(TinderI18n.t("Write your go-to conversation opener…", "Nhập câu mở đầu yêu thích của bạn…"));
        input.setMinLines(2);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(TinderVaultStore.MAX_OPENER_LEN)});
        AlertDialog d = new AlertDialog.Builder(host)
                .setTitle(TinderI18n.t("Add Custom Opener", "Thêm câu mở đầu riêng"))
                .setView(input)
                .setNegativeButton(TinderI18n.t("Cancel", "Hủy"), null)
                .setPositiveButton(TinderI18n.t("Save", "Lưu"), (dlg, w) -> {
                    String raw = input.getText() != null ? input.getText().toString() : "";
                    if (TinderVaultStore.addCustomOpener(raw)) {
                        Toast.makeText(host, TinderI18n.t("Opener saved", "Đã lưu câu mở đầu"), Toast.LENGTH_SHORT).show();
                        rebuildUi();
                    }
                })
                .create();
        TinderAppLock.secureDialog(d);
        TinderAppLock.trackOwnedDialog(d);
        d.show();
    }

    private void openSwipeGuardModal() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(12), dp(20), dp(8));

        int todayTotal = TinderSwipeStats.getTodayLikes()
                + TinderSwipeStats.getTodayPasses()
                + TinderSwipeStats.getTodaySuperLikes();
        int curCap = TinderVaultStore.getDailySwipeCap();
        int effectiveLimit = TinderVaultStore.getEffectiveDailySwipeLimit();
        boolean active = TinderSettings.isFeatureActive(TinderPatchFeature.DAILY_SWIPE_GUARD);

        TextView status = new TextView(host);
        status.setText(TinderI18n.t(
                "Today: " + todayTotal + " / " + effectiveLimit + " swipes"
                        + (active ? " (Guard ON)" : " (Toggle 'Daily swipe focus guard' ON to alert)"),
                "Hôm nay: " + todayTotal + " / " + effectiveLimit + " lượt quẹt"
                        + (active ? " (Đang BẬT)" : " (Bật 'Giới hạn lượt quẹt mỗi ngày' để nhận cảnh báo)")));
        status.setPadding(0, 0, 0, dp(10));
        box.addView(status);

        TextView capLabel = new TextView(host);
        capLabel.setText(TinderI18n.t("Base Daily Cap: ", "Hạn mức gốc mỗi ngày: ") + curCap);
        box.addView(capLabel);

        SeekBar sb = new SeekBar(host);
        int steps = (TinderVaultStore.MAX_DAILY_SWIPE_CAP - TinderVaultStore.MIN_DAILY_SWIPE_CAP) / 5;
        sb.setMax(steps);
        sb.setProgress((curCap - TinderVaultStore.MIN_DAILY_SWIPE_CAP) / 5);
        final int[] pendingCap = new int[]{curCap};
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int val = TinderVaultStore.MIN_DAILY_SWIPE_CAP + (progress * 5);
                capLabel.setText(TinderI18n.t("Base Daily Cap: ", "Hạn mức gốc mỗi ngày: ") + val);
                if (fromUser) {
                    pendingCap[0] = val;
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                TinderVaultStore.setDailySwipeCap(pendingCap[0]);
            }
        });
        box.addView(sb);

        AlertDialog d = new AlertDialog.Builder(host)
                .setTitle(TinderI18n.t("Daily Swipe Focus Guard", "Giới hạn lượt quẹt mỗi ngày"))
                .setView(box)
                .setNeutralButton(TinderI18n.t("Snooze +25 Today", "Gia hạn +25 hôm nay"), (dlg, w) -> {
                    int next = TinderVaultStore.snoozeDailySwipeLimit();
                    Toast.makeText(host,
                            TinderI18n.t("Today's limit extended to " + next,
                                    "Đã nâng hạn mức hôm nay lên " + next),
                            Toast.LENGTH_SHORT).show();
                    rebuildUi();
                })
                .setPositiveButton(TinderI18n.t("Done", "Xong"), (dlg, w) -> rebuildUi())
                .create();
        TinderAppLock.secureDialog(d);
        TinderAppLock.trackOwnedDialog(d);
        d.show();
    }

    private void openOrientationLockModal() {
        String[] choices = new String[]{
                TinderI18n.t("Portrait Lock (Fixed vertical)", "Khóa dọc cố định (Portrait)"),
                TinderI18n.t("Sensor Portrait (Vertical + upside-down)", "Dọc linh hoạt theo cảm biến (Sensor Portrait)"),
                TinderI18n.t("Full Sensor (Allow landscape rotation)", "Xoay tự do mọi hướng (Full Sensor)")
        };
        int current = TinderSettings.getOrientationMode();
        AlertDialog d = new AlertDialog.Builder(host)
                .setTitle(TinderI18n.t("Screen Orientation Lock", "Khóa hướng xoay màn hình"))
                .setSingleChoiceItems(choices, current, (dlg, which) -> {
                    TinderSettings.setOrientationMode(which);
                    if (TinderSettings.isApplied(TinderPatchFeature.ORIENTATION_LOCK)) {
                        TinderSettings.setFeatureEnabled(TinderPatchFeature.ORIENTATION_LOCK, true);
                    }
                    TinderRuntime.refreshActiveWindow();
                    rebuildUi();
                    Toast.makeText(host, orientationModeLabel(which), Toast.LENGTH_SHORT).show();
                    dlg.dismiss();
                })
                .setPositiveButton(TinderI18n.t("Close", "Đóng"), null)
                .create();
        TinderAppLock.secureDialog(d);
        TinderAppLock.trackOwnedDialog(d);
        d.show();
    }

    private void openSwipeStatsModal() {
        String msg = TinderI18n.t(
                "Today:\n• Likes: " + TinderSwipeStats.getTodayLikes()
                        + "  |  Passes: " + TinderSwipeStats.getTodayPasses()
                        + "\n• Super Likes: " + TinderSwipeStats.getTodaySuperLikes()
                        + "  |  Rewinds: " + TinderSwipeStats.getTodayRewinds()
                        + "\n\nLifetime (Local Only):\n• Likes: " + TinderSwipeStats.getTotalLikes()
                        + "  |  Passes: " + TinderSwipeStats.getTotalPasses()
                        + "\n• Super Likes: " + TinderSwipeStats.getTotalSuperLikes()
                        + "  |  Rewinds: " + TinderSwipeStats.getTotalRewinds()
                        + "\n• Right-Swipe Rate: " + TinderSwipeStats.getRightSwipePercent() + "%"
                        + "\n• Ads Blocked: " + TinderSwipeStats.getTotalAdsBlocked()
                        + "\n• Upsells Blocked: " + TinderSwipeStats.getTotalUpsellsBlocked(),
                "Hôm nay:\n• Thích: " + TinderSwipeStats.getTodayLikes()
                        + "  |  Bỏ qua: " + TinderSwipeStats.getTodayPasses()
                        + "\n• Super Like: " + TinderSwipeStats.getTodaySuperLikes()
                        + "  |  Rewind: " + TinderSwipeStats.getTodayRewinds()
                        + "\n\nTổng cộng (100% Cục bộ):\n• Thích: " + TinderSwipeStats.getTotalLikes()
                        + "  |  Bỏ qua: " + TinderSwipeStats.getTotalPasses()
                        + "\n• Super Like: " + TinderSwipeStats.getTotalSuperLikes()
                        + "  |  Rewind: " + TinderSwipeStats.getTotalRewinds()
                        + "\n• Tỷ lệ quẹt phải: " + TinderSwipeStats.getRightSwipePercent() + "%"
                        + "\n• Quảng cáo đã chặn: " + TinderSwipeStats.getTotalAdsBlocked()
                        + "\n• Upsell đã chặn: " + TinderSwipeStats.getTotalUpsellsBlocked()
        );
        AlertDialog d = new AlertDialog.Builder(host)
                .setTitle(TinderI18n.t("Swipe Session Stats", "Thống kê phiên quẹt"))
                .setMessage(msg)
                .setNeutralButton(TinderI18n.t("Reset Stats", "Đặt lại"), (dlg, w) -> {
                    TinderSwipeStats.resetAll();
                    Toast.makeText(host, TinderI18n.t("Stats cleared", "Đã xóa thống kê"), Toast.LENGTH_SHORT).show();
                })
                .setPositiveButton(TinderI18n.t("Close", "Đóng"), null)
                .create();
        TinderAppLock.secureDialog(d);
        TinderAppLock.trackOwnedDialog(d);
        d.show();
    }

    private void openQuickProfilesModal() {
        String[] labels = new String[]{
                TinderI18n.t("Stealth Privacy (Anti-Screenshot + Ghost Typing + Trackers)",
                        "Ẩn danh tối đa (Chặn chụp/quay + Ẩn đang gõ + Chặn tracker)"),
                TinderI18n.t("Clean Deck (All Ads/Upsells OFF + Rewind + Distance + Block)",
                        "Quẹt sạch sẽ (Chặn mọi QC/Upsell + Rewind + Khoảng cách + Nút chặn)"),
                TinderI18n.t("Night OLED (AMOLED Black + 28% Warm Dimmer + 120Hz)",
                        "Đêm OLED (Đen thuần AMOLED + Dịu mắt 28% + 120Hz)")
        };
        String[] ids = {"stealth", "clean_deck", "night_oled"};

        AlertDialog.Builder b = new AlertDialog.Builder(host)
                .setTitle(TinderI18n.t("1-Tap Quick Profiles", "Hồ sơ cấu hình nhanh"))
                .setItems(labels, (dlg, idx) -> {
                    if (TinderSettings.applyQuickProfile(ids[idx])) {
                        Toast.makeText(host, TinderI18n.t("Profile applied", "Đã áp dụng hồ sơ"), Toast.LENGTH_SHORT).show();
                        rebuildUi();
                        TinderRuntime.refreshActiveWindow();
                    }
                })
                .setPositiveButton(TinderI18n.t("Close", "Đóng"), null);
        if (TinderSettings.hasProfileUndoSnapshot()) {
            b.setNeutralButton(TinderI18n.t("Undo Last Profile", "Hoàn tác hồ sơ trước"), (dlg, w) -> {
                if (TinderSettings.undoLastQuickProfile()) {
                    Toast.makeText(host, TinderI18n.t("Previous settings restored", "Đã hoàn tác cài đặt trước"),
                            Toast.LENGTH_SHORT).show();
                    rebuildUi();
                    TinderRuntime.refreshActiveWindow();
                }
            });
        }
        AlertDialog d = b.create();
        TinderAppLock.secureDialog(d);
        TinderAppLock.trackOwnedDialog(d);
        d.show();
    }

    private void openDisplayDimmerModal() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(12), dp(20), dp(8));

        TextView label = new TextView(host);
        label.setText(TinderI18n.t("Night Dimmer Intensity: ", "Cường độ lọc dịu mắt: ")
                + TinderSettings.getDimmerLevel() + "%");
        box.addView(label);

        SeekBar sb = new SeekBar(host);
        sb.setMax(65);
        sb.setProgress(TinderSettings.getDimmerLevel());
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                label.setText(TinderI18n.t("Night Dimmer Intensity: ", "Cường độ lọc dịu mắt: ") + progress + "%");
                if (fromUser) {
                    TinderSettings.setDimmerLevel(progress);
                    TinderWindowController.applyNightDimmerToDialog(host, TinderSettingsDialog.this);
                    TinderRuntime.refreshActiveWindow();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        box.addView(sb);

        Switch warmSw = new Switch(host);
        warmSw.setText(TinderI18n.t("Warm amber tint (reduces blue light)", "Ánh vàng ấm (giảm ánh sáng xanh)"));
        warmSw.setChecked(TinderSettings.isDimmerWarm());
        warmSw.setPadding(0, dp(12), 0, dp(8));
        warmSw.setOnCheckedChangeListener((b, c) -> {
            TinderSettings.setDimmerWarm(c);
            TinderWindowController.applyNightDimmerToDialog(host, TinderSettingsDialog.this);
            TinderRuntime.refreshActiveWindow();
        });
        box.addView(warmSw);

        AlertDialog d = new AlertDialog.Builder(host)
                .setTitle(TinderI18n.t("OLED Night Dimmer & Pill", "Màn hình đêm & Nút nổi X0R"))
                .setView(box)
                .setNeutralButton(TinderI18n.t("Reset Pill Position", "Đặt lại vị trí nút X0R"), (dlg, w) -> {
                    TinderSettings.savePillPosition(Float.NaN, Float.NaN);
                    TinderRuntime.refreshActiveWindow();
                    Toast.makeText(host, TinderI18n.t("Pill position reset", "Đã đặt lại vị trí nút X0R"),
                            Toast.LENGTH_SHORT).show();
                })
                .setPositiveButton(TinderI18n.t("Done", "Xong"), null)
                .create();
        d.setOnDismissListener(dlg -> rebuildUi());
        TinderAppLock.secureDialog(d);
        TinderAppLock.trackOwnedDialog(d);
        d.show();
    }

    private void openAppLockModal() {
        String[] actions = new String[]{
                TinderI18n.t("Set / Change 4-8 digit PIN (PBKDF2-100k)", "Đặt / Đổi mã PIN 4-8 chữ số (PBKDF2-100k)"),
                TinderI18n.t("Clear backup PIN", "Xóa mã PIN dự phòng"),
                TinderI18n.t("Lock Grace Timeout: " + TinderSettings.getLockTimeoutSeconds() + "s (tap to cycle)",
                        "Thời gian chờ khóa lại: " + TinderSettings.getLockTimeoutSeconds() + " giây (chạm để đổi)"),
                TinderI18n.t("Recents Shield with Lock: " + (TinderSettings.isRecentsShieldWithLockEnabled() ? "ON" : "OFF"),
                        "Che Đa nhiệm khi bật khóa: " + (TinderSettings.isRecentsShieldWithLockEnabled() ? "BẬT" : "TẮT"))
        };
        AlertDialog d = new AlertDialog.Builder(host)
                .setTitle(TinderI18n.t("App Lock & Security", "Khóa ứng dụng & Bảo mật"))
                .setItems(actions, (dlg, which) -> {
                    if (which == 0) {
                        TinderAppLock.confirmSensitiveChange(host, this::showSetPinDialog);
                    } else if (which == 1) {
                        TinderAppLock.confirmSensitiveChange(host, () -> {
                            TinderAppLock.clearPin();
                            if (TinderAppLock.isLockEnabled() && !TinderAppLock.hasDeviceLockAuth(host)) {
                                TinderSettings.setFeatureEnabled(TinderPatchFeature.BIOMETRIC_APP_LOCK, false);
                            }
                            Toast.makeText(host, TinderI18n.t("PIN cleared", "Đã xóa mã PIN"), Toast.LENGTH_SHORT).show();
                            rebuildUi();
                        });
                    } else if (which == 2) {
                        TinderAppLock.confirmSensitiveChange(host, () -> {
                            int cur = TinderSettings.getLockTimeoutSeconds();
                            int next = cur == 0 ? 15 : (cur == 15 ? 30 : (cur == 30 ? 60 : 0));
                            TinderSettings.setLockTimeoutSeconds(next);
                            Toast.makeText(host, TinderI18n.t("Timeout set to " + next + "s",
                                    "Đã đặt chờ khóa " + next + " giây"), Toast.LENGTH_SHORT).show();
                        });
                    } else if (which == 3) {
                        TinderAppLock.confirmSensitiveChange(host, () -> {
                            boolean next = !TinderSettings.isRecentsShieldWithLockEnabled();
                            TinderSettings.setRecentsShieldWithLockEnabled(next);
                            TinderRuntime.refreshActiveWindow();
                            Toast.makeText(host, next ? "ON" : "OFF", Toast.LENGTH_SHORT).show();
                        });
                    }
                })
                .setPositiveButton(TinderI18n.t("Close", "Đóng"), null)
                .create();
        TinderAppLock.secureSensitiveDialog(d);
        TinderAppLock.trackOwnedDialog(d);
        d.show();
    }

    private void showSetPinDialog() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(12), dp(20), dp(8));

        EditText pin1 = new EditText(host);
        pin1.setHint(TinderI18n.t("New PIN (4-8 digits)", "Mã PIN mới (4-8 chữ số)"));
        pin1.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pin1.setFilters(new InputFilter[]{new InputFilter.LengthFilter(8)});
        box.addView(pin1);

        EditText pin2 = new EditText(host);
        pin2.setHint(TinderI18n.t("Confirm PIN", "Nhập lại mã PIN"));
        pin2.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pin2.setFilters(new InputFilter[]{new InputFilter.LengthFilter(8)});
        box.addView(pin2);

        AlertDialog d = new AlertDialog.Builder(host)
                .setTitle(TinderI18n.t("Configure Backup PIN", "Thiết lập mã PIN dự phòng"))
                .setView(box)
                .setNegativeButton(TinderI18n.t("Cancel", "Hủy"), null)
                .setPositiveButton(TinderI18n.t("Save", "Lưu"), null)
                .create();
        TinderAppLock.secureSensitiveDialog(d);
        TinderAppLock.trackOwnedDialog(d);
        d.setOnShowListener(dlg -> {
            android.widget.Button saveBtn = d.getButton(AlertDialog.BUTTON_POSITIVE);
            saveBtn.setOnClickListener(v -> {
                if (TinderAppLock.isCurrentlyLocked()) {
                    d.dismiss();
                    return;
                }
                String p1 = pin1.getText() != null ? pin1.getText().toString().trim() : "";
                String p2 = pin2.getText() != null ? pin2.getText().toString().trim() : "";
                if (!TinderAppLock.isValidPinFormat(p1)) {
                    pin1.setError(TinderI18n.t("4-8 digits required", "Cần 4-8 chữ số"));
                    return;
                }
                if (!p1.equals(p2)) {
                    pin2.setError(TinderI18n.t("PINs do not match", "Mã PIN không khớp"));
                    return;
                }
                saveBtn.setEnabled(false);
                new Thread(() -> {
                    boolean saved = TinderAppLock.setPin(p1);
                    host.runOnUiThread(() -> {
                        if (host.isFinishing() || host.isDestroyed()) return;
                        saveBtn.setEnabled(true);
                        if (saved && !TinderAppLock.isCurrentlyLocked()) {
                            Toast.makeText(host, TinderI18n.t("PIN saved securely", "Đã lưu mã PIN an toàn"),
                                    Toast.LENGTH_SHORT).show();
                            d.dismiss();
                            rebuildUi();
                        }
                    });
                }, "TinderX0R-SetPin").start();
            });
        });
        d.show();
    }

    private void openDiagnosticsModal() {
        StringBuilder sb = new StringBuilder();
        sb.append("Package: ").append(host.getPackageName()).append('\n');
        sb.append("Bundle: v").append(BuildConfig.BUNDLE_VERSION).append('\n');
        sb.append("Applied patches: ").append(TinderSettings.getAppliedCount()).append('\n');
        sb.append("Active features: ").append(TinderSettings.getActiveFeatureCount()).append('\n');
        sb.append("Safe Mode: ").append(TinderLogger.isSafeModeActive()).append('\n');
        sb.append("\n--- ").append(TinderI18n.t("Login Compatibility (Non-Root)", "Hướng dẫn Đăng nhập (Không Root)")).append(" ---\n");
        sb.append(TinderI18n.t(
                "• Use Phone Number (SMS OTP) or Email OTP/Magic Link to sign in on non-root re-signed builds.\n"
                        + "• Google Sign-In is certificate-bound by Play Services and rejects re-signed APKs without root.\n"
                        + "• OAuth/OTP callback URLs are automatically excluded from link sanitization.\n",
                "• Hãy dùng Số điện thoại (SMS OTP) hoặc Email OTP/Magic Link để đăng nhập trên bản ký lại không root.\n"
                        + "• Đăng nhập Google bị Google Play Services khóa chặt theo chứng chỉ chữ ký gốc nên sẽ từ chối bản đã vá.\n"
                        + "• Mọi đường dẫn OAuth/OTP được tự động bảo vệ khỏi bộ lọc làm sạch liên kết.\n"));
        sb.append("\n--- Hook Hits ---\n");
        Map<String, Integer> hits = TinderHooks.snapshotHitCounts();
        if (hits.isEmpty()) {
            sb.append("(none yet)\n");
        } else {
            for (Map.Entry<String, Integer> e : hits.entrySet()) {
                sb.append("• ").append(e.getKey()).append(": ").append(e.getValue()).append('\n');
            }
        }
        sb.append("\n--- Redacted Logs ---\n");
        sb.append(TinderLogger.dumpRedactedLogs());

        AlertDialog d = new AlertDialog.Builder(host)
                .setTitle(TinderI18n.t("Diagnostics & Hook Status", "Chẩn đoán & Trạng thái Hook"))
                .setMessage(sb.toString())
                .setNeutralButton(TinderI18n.t("Copy Logs", "Sao chép nhật ký"), (dlg, w) -> {
                    boolean ok = TinderRuntime.copySensitiveToClipboard(host, "Tinder X0R Diagnostics", sb.toString());
                    Toast.makeText(host,
                            ok ? TinderI18n.t("Copied redacted logs (sensitive)", "Đã sao chép nhật ký (ẩn bí mật)")
                                    : TinderI18n.t("Copy failed", "Sao chép thất bại"),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(TinderI18n.t("Clear Logs", "Xóa nhật ký"), (dlg, w) -> {
                    TinderLogger.clearLogs();
                    Toast.makeText(host, TinderI18n.t("Logs cleared", "Đã xóa nhật ký"), Toast.LENGTH_SHORT).show();
                })
                .setPositiveButton(TinderI18n.t("Close", "Đóng"), null)
                .create();
        TinderAppLock.secureDialog(d);
        TinderAppLock.trackOwnedDialog(d);
        d.show();
    }

    private void openCacheCleanerModal() {
        AlertDialog d = new AlertDialog.Builder(host)
                .setTitle(TinderI18n.t("Safe Cache Cleaner", "Dọn bộ nhớ đệm an toàn"))
                .setMessage(TinderI18n.t(
                        "Clears image, network, and code caches using symlink-safe traversal. Your Tinder login and settings are untouched.",
                        "Xóa bộ nhớ đệm ảnh, mạng và mã tạm an toàn (chống symlink). Không ảnh hưởng đăng nhập hay cài đặt Tinder."))
                .setNegativeButton(TinderI18n.t("Cancel", "Hủy"), null)
                .setPositiveButton(TinderI18n.t("Clean Now", "Dọn ngay"), (dlg, w) -> {
                    new Thread(() -> {
                        long[] res = TinderWindowController.clearAppCachesSafely(host.getApplicationContext());
                        String mb = String.format(Locale.US, "%.2f MB", res[0] / (1024.0 * 1024.0));
                        host.runOnUiThread(() -> {
                            if (host.isFinishing() || host.isDestroyed()) return;
                            Toast.makeText(host,
                                    TinderI18n.t("Freed " + mb + " (" + res[1] + " files)",
                                            "Đã giải phóng " + mb + " (" + res[1] + " tệp)"),
                                    Toast.LENGTH_LONG).show();
                        });
                    }, "TinderX0R-CacheClean").start();
                })
                .create();
        TinderAppLock.secureDialog(d);
        TinderAppLock.trackOwnedDialog(d);
        d.show();
    }

    private void openBackupModal() {
        String[] opts = new String[]{
                TinderI18n.t("Export JSON to File (SAF)", "Xuất tệp JSON (SAF)"),
                TinderI18n.t("Import JSON from File (SAF)", "Nhập từ tệp JSON (SAF)"),
                TinderI18n.t("Copy JSON to Clipboard (Sensitive)", "Sao chép JSON vào khay nhớ tạm"),
                TinderI18n.t("Paste JSON Backup", "Dán nội dung JSON sao lưu"),
                TinderI18n.t("Reset Non-Security Defaults", "Đặt lại mặc định (Giữ khóa bảo mật)")
        };
        AlertDialog d = new AlertDialog.Builder(host)
                .setTitle(TinderI18n.t("JSON Settings Backup", "Sao lưu & Khôi phục JSON"))
                .setItems(opts, (dlg, which) -> {
                    if (which == 0) {
                        if (host instanceof TinderSettingsActivity) {
                            ((TinderSettingsActivity) host).launchSafExportJson();
                        }
                    } else if (which == 1) {
                        TinderAppLock.confirmSensitiveChange(host, () -> {
                            if (host instanceof TinderSettingsActivity) {
                                ((TinderSettingsActivity) host).launchSafImportJson();
                            }
                        });
                    } else if (which == 2) {
                        String json = TinderSettings.exportJson();
                        boolean ok = TinderRuntime.copySensitiveToClipboard(host, "Tinder X0R Backup", json);
                        Toast.makeText(host,
                                ok ? TinderI18n.t("Copied JSON backup (PIN excluded)", "Đã sao chép JSON (không kèm PIN)")
                                        : TinderI18n.t("Copy failed", "Sao chép thất bại"),
                                Toast.LENGTH_SHORT).show();
                    } else if (which == 3) {
                        TinderAppLock.confirmSensitiveChange(host, this::showPasteJsonDialog);
                    } else if (which == 4) {
                        TinderAppLock.confirmSensitiveChange(host, () -> {
                            TinderSettings.resetDefaultsPreserveSecurity();
                            Toast.makeText(host, TinderI18n.t("Defaults restored", "Đã đặt lại mặc định"),
                                    Toast.LENGTH_SHORT).show();
                            rebuildUi();
                            TinderRuntime.refreshActiveWindow();
                        });
                    }
                })
                .setPositiveButton(TinderI18n.t("Close", "Đóng"), null)
                .create();
        TinderAppLock.secureDialog(d);
        TinderAppLock.trackOwnedDialog(d);
        d.show();
    }

    private void showPasteJsonDialog() {
        EditText input = new EditText(host);
        input.setHint("{ \"schema\": \"zaxor-tinder-settings-v1\", ... }");
        input.setMinLines(4);
        input.setMaxLines(10);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(65536)});
        AlertDialog d = new AlertDialog.Builder(host)
                .setTitle(TinderI18n.t("Paste JSON Backup", "Dán JSON sao lưu"))
                .setView(input)
                .setNegativeButton(TinderI18n.t("Cancel", "Hủy"), null)
                .setPositiveButton(TinderI18n.t("Import", "Khôi phục"), (dlg, w) -> {
                    String raw = input.getText() != null ? input.getText().toString() : "";
                    boolean ok = TinderSettings.importJson(raw);
                    Toast.makeText(host,
                            ok ? TinderI18n.t("Settings restored", "Khôi phục thành công")
                                    : TinderI18n.t("Invalid JSON backup", "JSON không hợp lệ"),
                            Toast.LENGTH_SHORT).show();
                    if (ok) {
                        rebuildUi();
                        TinderRuntime.refreshActiveWindow();
                    }
                })
                .create();
        TinderAppLock.secureDialog(d);
        TinderAppLock.trackOwnedDialog(d);
        d.show();
    }

    private void openAboutModal() {
        AuroraAboutDialog.show(
                host, tinderBrandSpec(),
                TinderSettings.getActiveFeatureCount(),
                TinderSettings.getAppliedCount(),
                isViUi());
    }

    // ---- UI Builders ----

    private TextView buildSectionLabel(String text) {
        return AuroraComponents.makeSectionHeading(host, aurora, text);
    }

    private LinearLayout makeCard(int bgColor, int strokeColor) {
        LinearLayout card = new LinearLayout(host);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(host, aurora, false, false, strokeColor));
        int p = dp(12);
        card.setPadding(p, dp(10), p, dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        card.setLayoutParams(lp);
        return card;
    }

    private int dp(int v) {
        return AuroraMotion.dp(host, v);
    }
}
