// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosSettingsDialog.java
// Java / Android API 26+ / Bilingual (VI/EN) Aurora X0R v2 Pinwheel Prism Control Hub for Photos X0R

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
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

import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.zaxor.aurora.AuroraAboutDialog;
import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

@SuppressWarnings("unused")
public final class PhotosSettingsDialog extends Dialog {

    private static final int ACCENT_BLUE = Color.parseColor("#4285F4");
    private static final int ACCENT_GREEN = Color.parseColor("#34A853");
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

    public PhotosSettingsDialog(Activity activity) {
        super(activity, android.R.style.Theme_Material_NoActionBar);
        this.host = activity;
    }

    private AuroraTokens.BrandSpec photosBrandSpec() {
        return new AuroraTokens.BrandSpec(
                "Photos X0R",
                "Next-Gen Gallery, EXIF & Privacy Suite",
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(host),
                ACCENT_BLUE,
                ACCENT_GREEN,
                ACCENT_AMBER,
                "https://github.com/K4Z3X0R/kazexor-patches",
                new String[]{
                        "Aurora X0R v3.6 UI Engine (14 Themes, 0.25x AGSL, Bento Ring Gauge, 80 Languages + 8 RTL & Adaptive 120Hz)",
                        "50 non-root patches for Google Photos 8.3.0 with Viewer EXIF HUD, Orientation Lock, Video Loudness, Notes Vault, .nomedia Shield, Hide AI/Promos, DCIM, Phenotype, Toolkit & App Lock",
                        "GPL-3.0 credits: bearinmindcat, lokesh-sparrow, rushiforai, RookieEnough/De-Vanced, hmy0901 & MorpheApp"
                }
        );
    }

    private boolean isViUi() {
        return PhotosI18n.isVietnamese();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, photosBrandSpec());
        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(aurora.bgTop));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
            PhotosAppLock.secureDialog(this);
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
        aurora = AuroraTokens.resolve(host, auroraConfig, photosBrandSpec());
        AuroraComponents.registerSecureHost(host, PhotosAppLock.isRecentsShieldRequired());
        Window w = getWindow();
        if (w != null) {
            AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
            PhotosAppLock.secureDialog(this);
        }
        if (AuroraConfig.hasLanguageModeStored(host)) {
            String globalLang = AuroraConfig.getLanguageMode(host);
            if (!globalLang.equals(PhotosSettings.getLanguage())) {
                PhotosSettings.setLanguage(globalLang);
            }
        }
        app.zaxor.aurora.AuroraI18n.applyLayoutDirection(rootContainer,
                app.zaxor.aurora.AuroraI18n.resolveForAurora(host, PhotosI18n.isVietnamese()));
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

        if (PhotosLogger.isSafeModeActive()) {
            body.addView(buildSafeModeBanner());
        }

        body.addView(buildMasterPauseCard());
        body.addView(buildSectionLabel(PhotosI18n.t("Quick Studios & Tools", "Công cụ & Tiện ích nhanh")));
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

        PhotosWindowController.applyNightDimmerToDialog(host, this);
    }

    private void rebuildHeroDashboard() {
        if (heroHolder == null) return;
        heroHolder.removeAllViews();
        int active = PhotosSettings.getActiveFeatureCount();
        int applied = PhotosSettings.getAppliedCount();
        View hero = AuroraHubChrome.buildHeroDashboard(
                host, photosBrandSpec(), auroraConfig, aurora,
                active, applied, isViUi(), this::rebuildUi, this::dismiss);
        heroHolder.addView(hero, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private String currentLangLabel() {
        return app.zaxor.aurora.AuroraI18n.chipLabel(PhotosSettings.getLanguage());
    }

    private View buildSafeModeBanner() {
        LinearLayout card = makeCard(aurora.danger, aurora.danger);
        TextView msg = new TextView(host);
        msg.setText(PhotosI18n.t(
                "CrashGuard Safe Mode is active after repeated crashes. Non-security hooks are paused.",
                "Chế độ An toàn CrashGuard đang bật sau nhiều lần văng app. Các hook thường đang tạm dừng."));
        msg.setTextColor(aurora.textPrimary);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        card.addView(msg);

        TextView clearBtn = AuroraComponents.makeButton(host, aurora,
                PhotosI18n.t("Exit Safe Mode", "Thoát Chế độ An toàn"), 2, v -> {
                    PhotosLogger.clearSafeMode();
                    rebuildUi();
                    PhotosRuntime.refreshActiveWindow();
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
        title.setText(PhotosI18n.t("Master Pause (Bypass non-security hooks)", "Tạm dừng toàn bộ (Trừ khóa bảo mật)"));
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(title);

        TextView desc = new TextView(host);
        desc.setText(PhotosI18n.t(
                "Temporarily restore stock Photos behavior without losing toggles. App Lock stays active.",
                "Tạm trả về hành vi Google Photos gốc mà không mất cài đặt. Khóa ứng dụng vẫn được giữ."));
        desc.setTextColor(aurora.textSecondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        desc.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        desc.setPaddingRelative(0, dp(2), dp(8), 0);
        texts.addView(desc);

        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, PhotosSettings.isMasterPaused());
        sw.setOnCheckedChangeListener((btn, checked) -> {
            if (PhotosAppLock.isLockEnabled()) {
                sw.setCheckedImmediate(!checked);
                PhotosAppLock.confirmSensitiveChange(host, () -> {
                    sw.setCheckedImmediate(checked);
                    PhotosSettings.setMasterPaused(checked);
                    rebuildUi();
                    PhotosRuntime.refreshActiveWindow();
                }, null);
                return;
            }
            PhotosSettings.setMasterPaused(checked);
            rebuildHeroDashboard();
            PhotosRuntime.refreshActiveWindow();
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

        String[][] items = {
                {"exif", PhotosI18n.t("EXIF Privacy Lab", "Xóa EXIF & GPS"),
                        PhotosI18n.t("Lossless JPEG scrub", "Xóa GPS giữ chất lượng")},
                {"exif_preview", PhotosI18n.t("EXIF Privacy Preview", "Kiểm tra EXIF/GPS"),
                        PhotosI18n.t("Audit latest JPEG GPS/XMP", "Soi GPS/EXIF/XMP/IPTC")},
                {"duplicates", PhotosI18n.t("Duplicate Photo Scanner", "Quét ảnh trùng lặp"),
                        PhotosI18n.t("Async SHA-256 inspector", "Soi trùng SHA-256 nền")},
                {"profiles", PhotosI18n.t("Quick Profiles", "Hồ sơ nhanh"),
                        PhotosI18n.t("Zen · OLED · Night", "1 chạm + Hoàn tác")},
                {"viewer", PhotosI18n.t("Viewer & Dimmer", "Trình xem & Dịu mắt"),
                        PhotosSettings.getViewerBrightnessPct() + "% · " + PhotosSettings.getDimmerIntensityPct() + "%"},
                {"applock", PhotosI18n.t("App Lock & PIN", "Khóa & Mã PIN"),
                        PhotosAppLock.hasCustomPin()
                                ? PhotosI18n.t("PIN configured", "Đã đặt mã PIN")
                                : PhotosI18n.t("Biometric / PIN", "Vân tay / PIN")},
                {"microg", PhotosI18n.t("MicroG-RE Guide", "Hướng dẫn MicroG"),
                        PhotosMicroGNotice.isMicroGInstalled(host)
                                ? PhotosI18n.t("MicroG detected", "Đã cài MicroG")
                                : PhotosI18n.t("Setup & account fix", "Cài đặt & tài khoản")},
                {"cache", PhotosI18n.t("Cache Cleaner", "Dọn bộ nhớ đệm"),
                        PhotosI18n.t("Safe cache cleanup", "Không đụng ảnh gốc")},
                {"diag", PhotosI18n.t("Diagnostics", "Chẩn đoán"),
                        PhotosI18n.t("Hits & redacted logs", "Hook & nhật ký")},
                {"backup", PhotosI18n.t("JSON Backup", "Sao lưu JSON"),
                        PhotosI18n.t("Export / Import / Reset", "Xuất / Nhập / Đặt lại")},
                {"phenotype", PhotosI18n.t("Phenotype Flags", "Cờ Phenotype"),
                        PhotosPhenotypeManager.getActivePreset() + " · " + PhotosPhenotypeManager.getOverrideCount() + " flags"},
                {"toolkit", PhotosI18n.t("Photos Toolkit", "Bộ công cụ Photos"),
                        PhotosI18n.t("Export Queue & Bridge", "Hàng đợi xuất & WebView")},
                {"timeline", PhotosI18n.t("Timeline Filter", "Lọc Dòng thời gian"),
                        PhotosTimelineFilter.getMode() + " · " + PhotosTimelineFilter.getConfiguredFolders().size()},
                {"floatingbar", PhotosI18n.t("Floating Tab Bar", "Thanh điều hướng nổi"),
                        PhotosSettings.getFloatingTabBarStyle()},
                {"notes", PhotosI18n.t("Photo Notes Vault", "Sổ ghi chú ảnh"),
                        PhotosNotesVault.listNotes().size() + PhotosI18n.t(" offline notes", " ghi chú offline")},
                {"spoof", PhotosI18n.t("Pixel Spoof Profile", "Giả lập thiết bị Pixel"),
                        PhotosSettings.getSpoofProfile()},
                {"journal", PhotosI18n.t("Photo Journal Vault", "Sổ tay ghi chú ảnh"),
                        PhotosJournalVault.listNotes().size() + " " + PhotosI18n.t("offline notes", "ghi chú nội bộ")},
                {"proxy", PhotosI18n.t("Per-App Proxy Router", "Proxy riêng HTTP/SOCKS5"),
                        PhotosProxyRouter.getProxyHost().isEmpty()
                                ? PhotosI18n.t("Not configured", "Chưa cấu hình")
                                : PhotosProxyRouter.getProxyType().toUpperCase(Locale.US) + " " + PhotosProxyRouter.getProxyHost() + ":" + PhotosProxyRouter.getProxyPort()}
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
        int applied = PhotosSettings.getAppliedCount();
        LinearLayout bar = AuroraComponents.makeSearchBar(
                host, aurora,
                PhotosI18n.t("Search " + applied + " features…", "Tìm " + applied + " tính năng…"),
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
                        app.zaxor.aurora.AuroraLanguagePickerDialog.show(host, photosBrandSpec(), PhotosSettings.getLanguage(), chosen -> {
                            PhotosSettings.setLanguage(chosen);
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

        addChip(row, PhotosI18n.t("All", "Tất cả"), "ALL", aurora.accent);
        addChip(row, PhotosI18n.t("Active", "Đang bật"), "ACTIVE", aurora.success);
        addChip(row, PhotosI18n.t("Inactive", "Đang tắt"), "INACTIVE", aurora.accentSecondary);
        addChip(row, PhotosI18n.t("★ Favorites", "★ Yêu thích"), "FAVORITES", 0xFFF59E0B);
        addChip(row, PhotosI18n.t("◷ Recent", "◷ Gần đây"), "RECENTS", aurora.accentTertiary);
        for (PhotosPatchFeature.Section sec : PhotosPatchFeature.Section.values()) {
            addChip(row, PhotosI18n.t(sec.titleEn, sec.titleVi), sec.name(), aurora.accent);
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
        String folded = PhotosI18n.normalizeSearch(searchQuery);
        Set<String> favs = "FAVORITES".equals(activeFilter) ? AuroraConfig.getFavorites(host) : null;
        List<String> recents = "RECENTS".equals(activeFilter) ? AuroraConfig.getRecents(host) : null;
        boolean isSmart = "ALL".equals(activeFilter) || "ACTIVE".equals(activeFilter)
                || "INACTIVE".equals(activeFilter) || "FAVORITES".equals(activeFilter)
                || "RECENTS".equals(activeFilter);
        int shown = 0;

        for (PhotosPatchFeature.Section sec : PhotosPatchFeature.Section.values()) {
            if (!isSmart && !sec.name().equals(activeFilter)) continue;
            boolean headerAdded = false;
            for (PhotosPatchFeature f : PhotosPatchFeature.values()) {
                if (f.section != sec) continue;
                if (!PhotosSettings.isApplied(f)) continue;
                boolean toggled = PhotosSettings.isFeatureToggledOn(f);
                if ("ACTIVE".equals(activeFilter) && !toggled) continue;
                if ("INACTIVE".equals(activeFilter) && toggled) continue;
                if (favs != null && !favs.contains(f.id)) continue;
                if (recents != null && !recents.contains(f.id)) continue;

                if (!folded.isEmpty()) {
                    String hay = PhotosI18n.normalizeSearch(f.titleEn + " " + f.titleVi + " " + f.descEn + " " + f.descVi + " " + f.id);
                    if (!hay.contains(folded)) continue;
                }

                if (!headerAdded) {
                    featureListContainer.addView(buildSectionLabel(PhotosI18n.t(sec.titleEn, sec.titleVi)));
                    headerAdded = true;
                }
                featureListContainer.addView(buildFeatureRow(f));
                shown++;
            }
        }

        if (shown == 0) {
            TextView empty = new TextView(host);
            empty.setText(PhotosI18n.t("No matching features found.", "Không tìm thấy tính năng phù hợp."));
            empty.setTextColor(aurora.textSecondary);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(12), dp(24), dp(12), dp(24));
            featureListContainer.addView(empty);
        }
    }

    private View buildFeatureRow(final PhotosPatchFeature f) {
        LinearLayout card = makeCard(0, 0);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        View star = AuroraHubChrome.makeFavoriteStarButton(host, aurora, f.id, () -> {
            if ("FAVORITES".equals(activeFilter)) renderFeatureList();
        });
        LinearLayout.LayoutParams starLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        starLp.setMarginEnd(dp(6));
        card.addView(star, starLp);

        LinearLayout texts = new LinearLayout(host);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(host);
        title.setText(f.getTitle() + (f.liveToggle ? "" : PhotosI18n.t(" · Restart", " · Khởi động lại")));
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        texts.addView(title);

        TextView desc = new TextView(host);
        desc.setText(f.getDescription());
        desc.setTextColor(aurora.textSecondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        desc.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        desc.setPaddingRelative(0, dp(2), dp(8), 0);
        texts.addView(desc);

        LinearLayout switchArea = new LinearLayout(host);
        switchArea.setOrientation(LinearLayout.HORIZONTAL);
        switchArea.setGravity(Gravity.CENTER_VERTICAL);
        switchArea.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(
                host, aurora, PhotosSettings.isFeatureToggledOn(f));
        sw.setOnCheckedChangeListener((btn, checked) -> {
            boolean isSec = f == PhotosPatchFeature.BIOMETRIC_APP_LOCK
                    || f == PhotosPatchFeature.PRIVACY_RECENTS_SHIELD;
            if (f == PhotosPatchFeature.BIOMETRIC_APP_LOCK && checked && !PhotosAppLock.isDeviceAuthAvailable(host)) {
                sw.setCheckedImmediate(false);
                Toast.makeText(host,
                        PhotosI18n.t("Set a PIN in App Lock Studio or enable device lock first",
                                "Hãy đặt mã PIN trong mục Khóa ứng dụng hoặc bật khóa máy trước"),
                        Toast.LENGTH_LONG).show();
                openStudioModal("applock");
                return;
            }
            if (isSec && PhotosAppLock.isLockEnabled()) {
                sw.setCheckedImmediate(!checked);
                PhotosAppLock.confirmSensitiveChange(host, () -> {
                    sw.setCheckedImmediate(checked);
                    PhotosSettings.setFeatureToggledOn(f, checked);
                    if (f == PhotosPatchFeature.BIOMETRIC_APP_LOCK && checked) {
                        PhotosAppLock.markSessionUnlocked();
                    }
                    AuroraConfig.recordRecent(host, f.id);
                    rebuildUi();
                    PhotosRuntime.refreshActiveWindow();
                }, null);
                return;
            }
            PhotosSettings.setFeatureToggledOn(f, checked);
            if (f == PhotosPatchFeature.BIOMETRIC_APP_LOCK && checked) {
                PhotosAppLock.markSessionUnlocked();
            }
            if (isSec) {
                AuroraComponents.registerSecureHost(host, PhotosAppLock.isRecentsShieldRequired());
                PhotosAppLock.secureDialog(this);
            }
            AuroraConfig.recordRecent(host, f.id);
            rebuildHeroDashboard();
            PhotosRuntime.refreshActiveWindow();
        });
        bindSingleStopSwitch(switchArea, sw);
        switchArea.addView(sw);
        card.addView(switchArea, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return card;
    }

    private void openStudioModal(String id) {
        if ("exif".equals(id)) {
            if (host instanceof PhotosSettingsActivity) {
                ((PhotosSettingsActivity) host).launchSafPickExifJpeg();
            }
        } else if ("exif_preview".equals(id)) {
            PhotosWaveVController.openLatestExifPrivacyPreviewDialog(host);
        } else if ("duplicates".equals(id)) {
            PhotosWaveVController.openDuplicateScannerDialog(host);
        } else if ("profiles".equals(id)) {
            showQuickProfilesDialog();
        } else if ("viewer".equals(id)) {
            showViewerAndDimmerDialog();
        } else if ("applock".equals(id)) {
            showAppLockStudioDialog();
        } else if ("microg".equals(id)) {
            AlertDialog dlg = new AlertDialog.Builder(host)
                    .setTitle(PhotosI18n.t("GmsCore / MicroG-RE Guide", "Hướng dẫn GmsCore / MicroG-RE"))
                    .setMessage(PhotosMicroGNotice.buildGuidanceText(host))
                    .setPositiveButton(PhotosI18n.t("Open MicroG-RE", "Mở MicroG-RE"),
                            (d, w) -> PhotosMicroGNotice.openMicroGSettingsOrDownload(host))
                    .setNegativeButton(PhotosI18n.t("Close", "Đóng"), null)
                    .create();
            PhotosAppLock.secureDialog(dlg);
            PhotosAppLock.trackOwnedDialog(dlg);
            dlg.show();
        } else if ("cache".equals(id)) {
            final Context appCtx = host.getApplicationContext();
            new Thread(() -> {
                final long bytes = PhotosWindowController.measureCacheBytes(appCtx);
                final String mb = String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
                host.runOnUiThread(() -> {
                    if (host.isFinishing() || host.isDestroyed()) return;
                    AlertDialog dlg = new AlertDialog.Builder(host)
                            .setTitle(PhotosI18n.t("Safe Cache Cleaner", "Dọn bộ nhớ đệm an toàn"))
                            .setMessage(PhotosI18n.t(
                                    "Temporary cache size: " + mb + "\nOnly internal/external cache folders are cleared. Local photos and databases are never touched.",
                                    "Dung lượng bộ nhớ đệm tạm: " + mb + "\nChỉ dọn thư mục cache tạm. Tuyệt đối không đụng tới ảnh gốc hay cơ sở dữ liệu."))
                            .setPositiveButton(PhotosI18n.t("Clear Cache", "Dọn ngay"), (d, w) -> {
                                new Thread(() -> {
                                    final long freed = PhotosWindowController.clearCacheSafe(appCtx);
                                    host.runOnUiThread(() -> {
                                        if (!host.isFinishing() && !host.isDestroyed()) {
                                            Toast.makeText(host,
                                                    PhotosI18n.t("Freed " + (freed / 1024) + " KB", "Đã giải phóng " + (freed / 1024) + " KB"),
                                                    Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                }, "PhotosX0R-CacheClear").start();
                            })
                            .setNegativeButton(PhotosI18n.t("Close", "Đóng"), null)
                            .create();
                    PhotosAppLock.secureDialog(dlg);
                    PhotosAppLock.trackOwnedDialog(dlg);
                    dlg.show();
                });
            }, "PhotosX0R-CacheMeasure").start();
        } else if ("diag".equals(id)) {
            String dump = PhotosLogger.dumpDiagnostics();
            AlertDialog dlg = new AlertDialog.Builder(host)
                    .setTitle(PhotosI18n.t("Photos X0R Diagnostics", "Chẩn đoán Photos X0R"))
                    .setMessage(dump)
                    .setPositiveButton(PhotosI18n.t("Copy Redacted", "Chép (đã ẩn dữ liệu)"), (d, w) -> {
                        PhotosRuntime.copySensitiveToClipboard(host, "Photos X0R Diagnostics", dump);
                        Toast.makeText(host, PhotosI18n.t("Copied securely", "Đã chép an toàn"), Toast.LENGTH_SHORT).show();
                    })
                    .setNeutralButton(PhotosI18n.t("Clear", "Xóa"), (d, w) -> PhotosLogger.clearLogs())
                    .setNegativeButton(PhotosI18n.t("Close", "Đóng"), null)
                    .create();
            PhotosAppLock.secureDialog(dlg);
            PhotosAppLock.trackOwnedDialog(dlg);
            dlg.show();
        } else if ("backup".equals(id)) {
            showBackupDialog();
        } else if ("phenotype".equals(id)) {
            showPhenotypeStudioDialog();
        } else if ("toolkit".equals(id)) {
            showToolkitStudioDialog();
        } else if ("timeline".equals(id)) {
            showTimelineFilterDialog();
        } else if ("floatingbar".equals(id)) {
            showFloatingTabBarDialog();
        } else if ("notes".equals(id)) {
            showPhotoNotesVaultDialog();
        } else if ("spoof".equals(id)) {
            showSpoofProfileDialog();
        } else if ("journal".equals(id)) {
            showJournalVaultDialog();
        } else if ("proxy".equals(id)) {
            showProxyRouterDialog();
        } else if ("about".equals(id)) {
            AuroraAboutDialog.show(host, photosBrandSpec(),
                    PhotosSettings.getActiveFeatureCount(), PhotosSettings.getAppliedCount(), isViUi());
        }
    }

    private void showPhotoNotesVaultDialog() {
        java.util.List<PhotosNotesVault.PhotoNote> notes = PhotosNotesVault.listNotes();
        AlertDialog.Builder b = new AlertDialog.Builder(host)
                .setTitle(PhotosI18n.t(
                        "Offline Photo Notes (" + notes.size() + "/" + PhotosNotesVault.MAX_NOTES + ")",
                        "Sổ ghi chú ảnh ngoại tuyến (" + notes.size() + "/" + PhotosNotesVault.MAX_NOTES + ")"));
        if (notes.isEmpty()) {
            b.setMessage(PhotosI18n.t(
                    "No offline photo/album notes yet. Tap 'Add Note' to store private captions locally.",
                    "Chưa có ghi chú nào. Bấm 'Thêm ghi chú' để lưu ghi chú ảnh riêng tư hoàn toàn offline."));
        } else {
            String[] labels = new String[notes.size()];
            for (int i = 0; i < notes.size(); i++) {
                PhotosNotesVault.PhotoNote n = notes.get(i);
                labels[i] = n.title + (n.body.isEmpty() ? "" : "\n" + n.body);
            }
            b.setItems(labels, (d, idx) -> {
                PhotosNotesVault.PhotoNote sel = notes.get(idx);
                AlertDialog detail = new AlertDialog.Builder(host)
                        .setTitle(sel.title)
                        .setMessage(sel.body.isEmpty() ? sel.title : sel.body)
                        .setNegativeButton(PhotosI18n.t("Delete", "Xóa"), (dd, ww) -> {
                            PhotosNotesVault.deleteNote(sel.id);
                            rebuildUi();
                        })
                        .setPositiveButton(PhotosI18n.t("Close", "Đóng"), null)
                        .create();
                PhotosAppLock.secureDialog(detail);
                PhotosAppLock.trackOwnedDialog(detail);
                detail.show();
            });
        }
        b.setPositiveButton(PhotosI18n.t("Add Note", "Thêm ghi chú"), (d, w) -> {
            LinearLayout box = new LinearLayout(host);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(18), dp(10), dp(18), dp(6));

            TextView tLbl = new TextView(host);
            tLbl.setText(PhotosI18n.t("Album or photo title", "Tên album hoặc ảnh"));
            box.addView(tLbl);
            EditText tEt = new EditText(host);
            int tId = View.generateViewId();
            tEt.setId(tId);
            tLbl.setLabelFor(tId);
            tEt.setMinHeight(dp(48));
            tEt.setHint(PhotosI18n.t("Album or photo title", "Tên album hoặc ảnh"));
            box.addView(tEt);

            TextView bLbl = new TextView(host);
            bLbl.setText(PhotosI18n.t("Private offline note", "Ghi chú riêng tư ngoại tuyến"));
            bLbl.setPadding(0, dp(8), 0, 0);
            box.addView(bLbl);
            EditText bEt = new EditText(host);
            int bId = View.generateViewId();
            bEt.setId(bId);
            bLbl.setLabelFor(bId);
            bEt.setMinHeight(dp(48));
            bEt.setHint(PhotosI18n.t("Private offline note…", "Ghi chú riêng tư ngoại tuyến…"));
            bEt.setMinLines(3);
            box.addView(bEt);

            AlertDialog addDlg = new AlertDialog.Builder(host)
                    .setTitle(PhotosI18n.t("New Offline Note", "Thêm ghi chú mới"))
                    .setView(box)
                    .setNegativeButton(PhotosI18n.t("Cancel", "Hủy"), null)
                    .setPositiveButton(PhotosI18n.t("Save", "Lưu"), null)
                    .create();
            addDlg.setOnShowListener(sd -> addDlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String titleVal = tEt.getText() != null ? tEt.getText().toString().trim() : "";
                String bodyVal = bEt.getText() != null ? bEt.getText().toString() : "";
                if (titleVal.isEmpty()) {
                    tEt.setError(PhotosI18n.t("Title is required", "Vui lòng nhập tiêu đề"));
                    tEt.requestFocus();
                    return;
                }
                if (PhotosNotesVault.addNote(titleVal, bodyVal)) {
                    Toast.makeText(host, PhotosI18n.t("Saved offline", "Đã lưu cục bộ"), Toast.LENGTH_SHORT).show();
                    addDlg.dismiss();
                    rebuildUi();
                }
            }));
            PhotosAppLock.secureDialog(addDlg);
            PhotosAppLock.trackOwnedDialog(addDlg);
            addDlg.show();
        });
        b.setNegativeButton(PhotosI18n.t("Close", "Đóng"), null);
        AlertDialog dlg = b.create();
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private void showQuickProfilesDialog() {
        String[] labels = PhotosSettings.hasProfileUndo()
                ? new String[]{
                        PhotosI18n.t("Zen Clean (Hide AI, Promos & Telemetry)", "Sạch tinh gọn (Ẩn AI, Quảng cáo & Theo dõi)"),
                        PhotosI18n.t("OLED Cinema (AMOLED + 120Hz + Brightness Boost)", "Rạp OLED (AMOLED + 120Hz + Tăng sáng)"),
                        PhotosI18n.t("Night Privacy (Dimmer + EXIF + Link Clean)", "Riêng tư ban đêm (Dịu mắt + EXIF + Sạch link)"),
                        PhotosI18n.t("Undo Last Profile", "Hoàn tác hồ sơ vừa áp dụng")
                }
                : new String[]{
                        PhotosI18n.t("Zen Clean (Hide AI, Promos & Telemetry)", "Sạch tinh gọn (Ẩn AI, Quảng cáo & Theo dõi)"),
                        PhotosI18n.t("OLED Cinema (AMOLED + 120Hz + Brightness Boost)", "Rạp OLED (AMOLED + 120Hz + Tăng sáng)"),
                        PhotosI18n.t("Night Privacy (Dimmer + EXIF + Link Clean)", "Riêng tư ban đêm (Dịu mắt + EXIF + Sạch link)")
                };
        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(PhotosI18n.t("Quick Profiles", "Hồ sơ nhanh 1 chạm"))
                .setItems(labels, (d, which) -> {
                    if (which == 0) PhotosSettings.applyQuickProfile("zen_clean");
                    else if (which == 1) PhotosSettings.applyQuickProfile("oled_cinema");
                    else if (which == 2) PhotosSettings.applyQuickProfile("night_privacy");
                    else if (which == 3) PhotosSettings.undoLastProfile();
                    rebuildUi();
                    PhotosRuntime.refreshActiveWindow();
                })
                .setNegativeButton(PhotosI18n.t("Close", "Đóng"), null)
                .create();
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private void showViewerAndDimmerDialog() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(host);
        title.setText(PhotosI18n.t("Viewer & OLED Dimmer", "Trình xem & Bộ lọc dịu mắt"));
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        if (android.os.Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        title.setPadding(0, 0, 0, dp(10));
        box.addView(title);

        TextView bLabel = new TextView(host);
        String bBase = PhotosI18n.t("Viewer brightness boost", "Độ sáng khi xem ảnh");
        bLabel.setText(bBase + ": " + PhotosSettings.getViewerBrightnessPct() + "%");
        bLabel.setTextColor(aurora.textPrimary);
        bLabel.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        box.addView(bLabel);

        AuroraComponents.AuroraSlider bSlider = new AuroraComponents.AuroraSlider(
                host, aurora, 40, 100, 1, PhotosSettings.getViewerBrightnessPct());
        int bSliderId = View.generateViewId();
        bSlider.setId(bSliderId);
        bLabel.setLabelFor(bSliderId);
        bSlider.setUnit("%");
        bSlider.setContentDescription(bBase);
        bSlider.setOnSliderChangeListener((val, fromUser) -> {
            bLabel.setText(bBase + ": " + val + "%");
            PhotosSettings.setViewerBrightnessPct(val);
        });
        bSlider.setOnSliderReleaseListener(PhotosRuntime::refreshActiveWindow);
        box.addView(bSlider);

        TextView dLabel = new TextView(host);
        String dBase = PhotosI18n.t("Night dimmer intensity", "Cường độ lọc dịu mắt");
        dLabel.setText(dBase + ": " + PhotosSettings.getDimmerIntensityPct() + "%");
        dLabel.setTextColor(aurora.textPrimary);
        dLabel.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        dLabel.setPadding(0, dp(12), 0, 0);
        box.addView(dLabel);

        AuroraComponents.AuroraSlider dSlider = new AuroraComponents.AuroraSlider(
                host, aurora, 0, 65, 1, PhotosSettings.getDimmerIntensityPct());
        int dSliderId = View.generateViewId();
        dSlider.setId(dSliderId);
        dLabel.setLabelFor(dSliderId);
        dSlider.setUnit("%");
        dSlider.setContentDescription(dBase);
        dSlider.setOnSliderChangeListener((val, fromUser) -> {
            dLabel.setText(dBase + ": " + val + "%");
            PhotosSettings.setDimmerIntensityPct(val);
        });
        dSlider.setOnSliderReleaseListener(PhotosRuntime::refreshActiveWindow);
        box.addView(dSlider);

        final Dialog[] modalRef = new Dialog[1];
        TextView warmBtn = AuroraComponents.makeButton(host, aurora,
                PhotosI18n.t("Warm Amber Tint: ", "Ám vàng dịu mắt: ") + (PhotosSettings.isDimmerWarm() ? "ON" : "OFF"),
                1, v -> {
                    PhotosSettings.setDimmerWarm(!PhotosSettings.isDimmerWarm());
                    if (modalRef[0] != null) modalRef[0].dismiss();
                    rebuildUi();
                    PhotosRuntime.refreshActiveWindow();
                });
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.topMargin = dp(12);
        box.addView(warmBtn, wlp);

        TextView autoBtn = AuroraComponents.makeButton(host, aurora,
                PhotosI18n.t("Dusk-to-Dawn: " + (PhotosSettings.isDimmerAutoNight() ? "ON" : "OFF"),
                        "Tự bật 20h-6h: " + (PhotosSettings.isDimmerAutoNight() ? "BẬT" : "TẮT")),
                1, v -> {
                    PhotosSettings.setDimmerAutoNight(!PhotosSettings.isDimmerAutoNight());
                    if (modalRef[0] != null) modalRef[0].dismiss();
                    rebuildUi();
                    PhotosRuntime.refreshActiveWindow();
                });
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = dp(8);
        box.addView(autoBtn, alp);

        TextView doneBtn = AuroraComponents.makeButton(host, aurora,
                PhotosI18n.t("Done", "Xong"), 0, v -> {
                    if (modalRef[0] != null) modalRef[0].dismiss();
                    rebuildUi();
                });
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = dp(10);
        box.addView(doneBtn, dlp);

        Dialog dlg = AuroraComponents.createGlassModal(host, aurora, auroraConfig, box);
        modalRef[0] = dlg;
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private void showAppLockStudioDialog() {
        String[] actions = {
                PhotosI18n.t("Set / Change Custom PIN (PBKDF2-100k)", "Đặt / Đổi mã PIN riêng (PBKDF2-100k)"),
                PhotosI18n.t("Remove Custom PIN", "Xóa mã PIN riêng"),
                PhotosI18n.t("Lock grace timeout: " + PhotosSettings.getLockTimeoutSeconds() + "s (Cycle)",
                        "Thời gian khóa lại: " + PhotosSettings.getLockTimeoutSeconds() + "s (Đổi)")
        };
        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(PhotosI18n.t("App Lock & Security Studio", "Cấu hình Khóa ứng dụng"))
                .setItems(actions, (d, which) -> {
                    if (which == 0) {
                        PhotosAppLock.confirmSensitiveChange(host, this::promptSetPin, null);
                    } else if (which == 1) {
                        PhotosAppLock.confirmSensitiveChange(host, () -> {
                            PhotosAppLock.clearCustomPin();
                            if (PhotosAppLock.isLockEnabled() && !PhotosAppLock.isSystemAuthenticatorAvailable(host)) {
                                PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.BIOMETRIC_APP_LOCK, false);
                                PhotosAppLock.markSessionUnlocked();
                                Toast.makeText(host,
                                        PhotosI18n.t("PIN removed; App Lock disabled (no system biometric/PIN)",
                                                "Đã xóa mã PIN; tự tắt Khóa ứng dụng vì không có khóa hệ thống"),
                                        Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(host, PhotosI18n.t("Custom PIN removed", "Đã xóa mã PIN"), Toast.LENGTH_SHORT).show();
                            }
                            rebuildUi();
                        }, null);
                    } else if (which == 2) {
                        PhotosAppLock.confirmSensitiveChange(host, () -> {
                            int cur = PhotosSettings.getLockTimeoutSeconds();
                            int next = cur == 0 ? 15 : (cur == 15 ? 60 : (cur == 60 ? 300 : 0));
                            PhotosSettings.setLockTimeoutSeconds(next);
                            Toast.makeText(host, PhotosI18n.t("Grace timeout: " + next + "s", "Khóa lại sau: " + next + " giây"),
                                    Toast.LENGTH_SHORT).show();
                            rebuildUi();
                        }, null);
                    }
                })
                .setNegativeButton(PhotosI18n.t("Close", "Đóng"), null)
                .create();
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private void promptSetPin() {
        EditText input = new EditText(host);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(12)});
        input.setHint(PhotosI18n.t("4-12 digits", "4-12 chữ số"));
        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(PhotosI18n.t("Set Photos X0R PIN", "Đặt mã PIN Photos X0R"))
                .setView(input)
                .setPositiveButton(PhotosI18n.t("Save", "Lưu"), (d, w) -> {
                    String p = input.getText() != null ? input.getText().toString().trim() : "";
                    if (p.length() < 4) {
                        Toast.makeText(host, PhotosI18n.t("PIN must be at least 4 digits", "Mã PIN phải tối thiểu 4 chữ số"),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (PhotosAppLock.setCustomPin(p)) {
                        PhotosAppLock.markSessionUnlocked();
                        Toast.makeText(host, PhotosI18n.t("PIN saved securely", "Đã lưu mã PIN an toàn"),
                                Toast.LENGTH_SHORT).show();
                        rebuildUi();
                    }
                })
                .setNegativeButton(PhotosI18n.t("Cancel", "Hủy"), null)
                .create();
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private void showBackupDialog() {
        String[] actions = {
                PhotosI18n.t("Export JSON via File Picker (SAF)", "Xuất tệp JSON (SAF)"),
                PhotosI18n.t("Import JSON via File Picker (SAF)", "Nhập tệp JSON (SAF)"),
                PhotosI18n.t("Copy JSON to Clipboard (Sensitive)", "Sao chép JSON vào khay nhớ tạm"),
                PhotosI18n.t("Reset Non-Security Defaults", "Đặt lại mặc định (giữ khóa bảo mật)")
        };
        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(PhotosI18n.t("Backup & Restore", "Sao lưu & Khôi phục"))
                .setItems(actions, (d, which) -> {
                    if (which == 0 && host instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) host).launchSafExportJson();
                    } else if (which == 1 && host instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) host).launchSafImportJson();
                    } else if (which == 2) {
                        PhotosRuntime.copySensitiveToClipboard(host, "Photos X0R Backup", PhotosSettings.exportJson());
                        Toast.makeText(host, PhotosI18n.t("Backup JSON copied", "Đã sao chép JSON"), Toast.LENGTH_SHORT).show();
                    } else if (which == 3) {
                        PhotosAppLock.confirmSensitiveChange(host, () -> {
                            PhotosSettings.resetNonSecurityDefaults();
                            rebuildUi();
                            PhotosRuntime.refreshActiveWindow();
                            Toast.makeText(host, PhotosI18n.t("Defaults restored", "Đã khôi phục mặc định"), Toast.LENGTH_SHORT).show();
                        }, null);
                    }
                })
                .setNegativeButton(PhotosI18n.t("Close", "Đóng"), null)
                .create();
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private LinearLayout makeCard(int strokeOverride, int tintOverride) {
        LinearLayout card = new LinearLayout(host);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(host, aurora, false, false, strokeOverride));
        card.setPadding(dp(12), dp(11), dp(12), dp(11));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        card.setLayoutParams(lp);
        return card;
    }

    private TextView buildSectionLabel(String text) {
        return AuroraComponents.makeSectionHeading(host, aurora, text);
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, host.getResources().getDisplayMetrics());
    }

    private void showPhenotypeStudioDialog() {
        String cur = PhotosPhenotypeManager.getActivePreset();
        String[] actions = {
                PhotosI18n.t("Preset: Ultra Pixel (HDR & RAW)", "Gói: Ultra Pixel (HDR & RAW)"),
                PhotosI18n.t("Preset: Modern UI (Floating Bar & Carousel)", "Gói: Modern UI (Thanh nổi & Băng chuyền)"),
                PhotosI18n.t("Preset: Pro Editor (Tone & Depth)", "Gói: Pro Editor (Chỉnh sửa chuyên sâu)"),
                PhotosI18n.t("Add Custom Boolean Flag Override", "Thêm cờ Boolean tùy chỉnh"),
                PhotosI18n.t("Clear All Overrides", "Xóa toàn bộ ghi đè")
        };
        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(PhotosI18n.t("Phenotype Flag Manager (" + cur + ")", "Quản lý cờ Phenotype (" + cur + ")"))
                .setItems(actions, (d, which) -> {
                    if (which == 0) {
                        PhotosPhenotypeManager.applyPreset(PhotosPhenotypeManager.PRESET_ULTRA_PIXEL);
                        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PHENOTYPE_FLAG_MANAGER, true);
                    } else if (which == 1) {
                        PhotosPhenotypeManager.applyPreset(PhotosPhenotypeManager.PRESET_MODERN_UI);
                        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PHENOTYPE_FLAG_MANAGER, true);
                    } else if (which == 2) {
                        PhotosPhenotypeManager.applyPreset(PhotosPhenotypeManager.PRESET_EDITOR);
                        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PHENOTYPE_FLAG_MANAGER, true);
                    } else if (which == 3) {
                        promptAddPhenotypeFlag();
                        return;
                    } else if (which == 4) {
                        PhotosPhenotypeManager.clearOverrides();
                    }
                    rebuildUi();
                    Toast.makeText(host, PhotosI18n.t("Phenotype preset updated", "Đã cập nhật gói Phenotype"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(PhotosI18n.t("Close", "Đóng"), null)
                .create();
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private void promptAddPhenotypeFlag() {
        EditText input = new EditText(host);
        input.setHint("Namespace__flag_name=true");
        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(PhotosI18n.t("Set Phenotype Boolean Flag", "Đặt cờ Phenotype Boolean"))
                .setView(input)
                .setPositiveButton(PhotosI18n.t("Save", "Lưu"), (d, w) -> {
                    String raw = input.getText() != null ? input.getText().toString().trim() : "";
                    if (raw.isEmpty()) return;
                    String[] parts = raw.split("=", 2);
                    boolean val = parts.length < 2 || Boolean.parseBoolean(parts[1].trim());
                    PhotosPhenotypeManager.setBooleanOverride(parts[0].trim(), val);
                    PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PHENOTYPE_FLAG_MANAGER, true);
                    rebuildUi();
                })
                .setNegativeButton(PhotosI18n.t("Cancel", "Hủy"), null)
                .create();
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private void showToolkitStudioDialog() {
        int pending = PhotosToolkit.countByStatus(PhotosToolkit.STATUS_PENDING);
        int done = PhotosToolkit.countByStatus(PhotosToolkit.STATUS_COMPLETED);
        boolean paused = PhotosToolkit.isQueuePaused();
        String[] actions = {
                paused ? PhotosI18n.t("Resume Batch Export Queue", "Tiếp tục hàng đợi xuất")
                        : PhotosI18n.t("Pause Batch Export Queue", "Tạm dừng hàng đợi xuất"),
                PhotosI18n.t("Retry Failed Exports", "Thử lại mục lỗi"),
                PhotosI18n.t("Clear Completed (" + done + ")", "Xóa mục đã xong (" + done + ")"),
                PhotosI18n.t("Open Local WebView Toolkit", "Mở Bộ công cụ WebView nội bộ")
        };
        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(PhotosI18n.t("Photos Toolkit (Pending: " + pending + ")", "Bộ công cụ Photos (Chờ: " + pending + ")"))
                .setItems(actions, (d, which) -> {
                    if (which == 0) {
                        if (paused) PhotosToolkit.resumeQueue();
                        else PhotosToolkit.pauseQueue();
                    } else if (which == 1) {
                        PhotosToolkit.retryFailed();
                    } else if (which == 2) {
                        PhotosToolkit.clearCompleted();
                    } else if (which == 3) {
                        showWebViewToolkitModal();
                        return;
                    }
                    rebuildUi();
                })
                .setNegativeButton(PhotosI18n.t("Close", "Đóng"), null)
                .create();
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private void showWebViewToolkitModal() {
        try {
            android.webkit.WebView webView = new android.webkit.WebView(host);
            android.webkit.WebSettings ws = webView.getSettings();
            ws.setJavaScriptEnabled(true);
            ws.setAllowFileAccess(false);
            ws.setAllowContentAccess(false);
            webView.addJavascriptInterface(new PhotosToolkit.WebBridge(), "PhotosToolkitBridge");
            webView.loadDataWithBaseURL("https://localhost/", PhotosToolkit.buildLocalToolkitHtml(isViUi()),
                    "text/html", "utf-8", null);
            AlertDialog dlg = new AlertDialog.Builder(host)
                    .setTitle(PhotosI18n.t("WebView Toolkit Bridge", "Cầu nối WebView Toolkit"))
                    .setView(webView)
                    .setNegativeButton(PhotosI18n.t("Close", "Đóng"), null)
                    .create();
            PhotosAppLock.secureDialog(dlg);
            PhotosAppLock.trackOwnedDialog(dlg);
            dlg.show();
        } catch (Throwable e) {
            Toast.makeText(host, PhotosI18n.t("WebView unavailable", "WebView không khả dụng"), Toast.LENGTH_SHORT).show();
        }
    }

    private void showTimelineFilterDialog() {
        String mode = PhotosTimelineFilter.getMode();
        Set<String> folders = PhotosTimelineFilter.getConfiguredFolders();
        String[] actions = {
                PhotosI18n.t("Switch Mode (Current: " + mode + ")", "Đổi chế độ (Hiện tại: " + mode + ")"),
                PhotosI18n.t("Toggle 'Screenshots'", "Bật/tắt 'Screenshots'"),
                PhotosI18n.t("Toggle 'WhatsApp Images'", "Bật/tắt 'WhatsApp Images'"),
                PhotosI18n.t("Toggle 'Download'", "Bật/tắt 'Download'"),
                PhotosI18n.t("Add Custom Folder Name", "Thêm tên thư mục tùy chỉnh"),
                PhotosI18n.t("Clear All (" + folders.size() + ")", "Xóa hết (" + folders.size() + ")")
        };
        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(PhotosI18n.t("Timeline Folder Filter", "Lọc thư mục Dòng thời gian"))
                .setItems(actions, (d, which) -> {
                    if (which == 0) {
                        String next = PhotosTimelineFilter.MODE_ALLOWLIST.equals(mode)
                                ? PhotosTimelineFilter.MODE_BLOCKLIST
                                : PhotosTimelineFilter.MODE_ALLOWLIST;
                        PhotosTimelineFilter.setMode(next);
                    } else if (which == 1) {
                        PhotosTimelineFilter.toggleFolder("Screenshots");
                    } else if (which == 2) {
                        PhotosTimelineFilter.toggleFolder("WhatsApp Images");
                    } else if (which == 3) {
                        PhotosTimelineFilter.toggleFolder("Download");
                    } else if (which == 4) {
                        promptAddTimelineFolder();
                        return;
                    } else if (which == 5) {
                        PhotosTimelineFilter.setConfiguredFolders(null);
                    }
                    PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.TIMELINE_FOLDER_FILTER, true);
                    rebuildUi();
                })
                .setNegativeButton(PhotosI18n.t("Close", "Đóng"), null)
                .create();
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private void promptAddTimelineFolder() {
        EditText input = new EditText(host);
        input.setHint("e.g. Telegram, Pictures");
        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(PhotosI18n.t("Add Timeline Folder", "Thêm thư mục Dòng thời gian"))
                .setView(input)
                .setPositiveButton(PhotosI18n.t("Add", "Thêm"), (d, w) -> {
                    String val = input.getText() != null ? input.getText().toString().trim() : "";
                    if (!val.isEmpty()) {
                        PhotosTimelineFilter.addFolder(val);
                        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.TIMELINE_FOLDER_FILTER, true);
                        rebuildUi();
                    }
                })
                .setNegativeButton(PhotosI18n.t("Cancel", "Hủy"), null)
                .create();
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private void showFloatingTabBarDialog() {
        String[] styles = {"stock", "compact", "minimal"};
        String[] labels = {
                PhotosI18n.t("Stock (Default)", "Gốc (Mặc định)"),
                PhotosI18n.t("Compact (Tighter Padding)", "Gọn (Giảm khoảng trống)"),
                PhotosI18n.t("Minimal (Icons Only)", "Tối giản (Chỉ hiện biểu tượng)")
        };
        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(PhotosI18n.t("Floating Tab Bar Style", "Kiểu thanh điều hướng nổi"))
                .setItems(labels, (d, which) -> {
                    PhotosSettings.setFloatingTabBarStyle(styles[which]);
                    PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.FLOATING_TAB_BAR, !"stock".equals(styles[which]));
                    rebuildUi();
                    PhotosRuntime.refreshActiveWindow();
                })
                .setNegativeButton(PhotosI18n.t("Close", "Đóng"), null)
                .create();
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private void showSpoofProfileDialog() {
        String[] profiles = {"auto", "pixel_xl", "pixel_5", "pixel_9_pro_xl"};
        String[] labels = {
                PhotosI18n.t("Auto (Pixel XL Unlimited Original)", "Tự động (Pixel XL gốc không giới hạn)"),
                PhotosI18n.t("Pixel XL (Unlimited Original Quality)", "Pixel XL (Chất lượng gốc không giới hạn)"),
                PhotosI18n.t("Pixel 5 (Unlimited Storage Saver)", "Pixel 5 (Tiết kiệm dung lượng không giới hạn)"),
                PhotosI18n.t("Pixel 9 Pro XL (Latest Pixel Features)", "Pixel 9 Pro XL (Tính năng Pixel mới nhất)")
        };
        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(PhotosI18n.t("Pixel Spoof Profile", "Hồ sơ giả lập Pixel"))
                .setItems(labels, (d, which) -> {
                    PhotosSettings.setSpoofProfile(profiles[which]);
                    PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.SPOOF_FEATURES, true);
                    rebuildUi();
                    Toast.makeText(host, PhotosI18n.t("Spoof profile: " + profiles[which], "Đã chọn hồ sơ: " + profiles[which]),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(PhotosI18n.t("Close", "Đóng"), null)
                .create();
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private void showJournalVaultDialog() {
        List<PhotosJournalVault.NoteEntry> notes = PhotosJournalVault.listNotes();
        StringBuilder body = new StringBuilder();
        if (notes.isEmpty()) {
            body.append(PhotosI18n.t("No offline photo notes saved yet.", "Chưa có ghi chú ảnh ngoại tuyến nào."));
        } else {
            for (int i = 0; i < Math.min(notes.size(), 15); i++) {
                PhotosJournalVault.NoteEntry e = notes.get(i);
                body.append("• ").append(e.title);
                if (!e.body.isEmpty()) body.append("\n  ").append(e.body);
                body.append("\n\n");
            }
        }
        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(PhotosI18n.t("Offline Photo Journal (" + notes.size() + ")", "Sổ tay ảnh ngoại tuyến (" + notes.size() + ")"))
                .setMessage(body.toString().trim())
                .setPositiveButton(PhotosI18n.t("Add Note", "Thêm ghi chú"), (d, w) -> showAddJournalNoteDialog())
                .setNeutralButton(PhotosI18n.t("Copy Export", "Chép toàn bộ"), (d, w) -> {
                    String txt = PhotosJournalVault.exportPlainText();
                    if (!txt.isEmpty()) {
                        PhotosRuntime.copySensitiveToClipboard(host, "Photos X0R Journal", txt);
                        Toast.makeText(host, PhotosI18n.t("Exported to clipboard", "Đã chép vào bộ nhớ tạm"), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(PhotosI18n.t("Close", "Đóng"), null)
                .create();
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private void showAddJournalNoteDialog() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(10), dp(18), dp(4));
        EditText titleIn = new EditText(host);
        titleIn.setHint(PhotosI18n.t("Title (e.g. Da Lat Trip)", "Tiêu đề (VD: Chuyến đi Đà Lạt)"));
        box.addView(titleIn);
        EditText bodyIn = new EditText(host);
        bodyIn.setHint(PhotosI18n.t("Caption / lens / album note...", "Chú thích / ống kính / ghi chú album..."));
        box.addView(bodyIn);
        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(PhotosI18n.t("New Offline Note", "Ghi chú ngoại tuyến mới"))
                .setView(box)
                .setPositiveButton(PhotosI18n.t("Save", "Lưu"), (d, w) -> {
                    if (PhotosJournalVault.addNote(titleIn.getText().toString(), bodyIn.getText().toString())) {
                        rebuildUi();
                        Toast.makeText(host, PhotosI18n.t("Note saved locally", "Đã lưu ghi chú trên máy"), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(PhotosI18n.t("Cancel", "Hủy"), null)
                .create();
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private void showProxyRouterDialog() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(10), dp(18), dp(4));
        EditText typeIn = new EditText(host);
        typeIn.setHint("http or socks");
        typeIn.setText(PhotosProxyRouter.getProxyType());
        box.addView(typeIn);
        EditText hostIn = new EditText(host);
        hostIn.setHint(PhotosI18n.t("Proxy host (e.g. 127.0.0.1)", "Địa chỉ host proxy"));
        hostIn.setText(PhotosProxyRouter.getProxyHost());
        box.addView(hostIn);
        EditText portIn = new EditText(host);
        portIn.setInputType(InputType.TYPE_CLASS_NUMBER);
        portIn.setHint(PhotosI18n.t("Port (1-65535)", "Cổng (1-65535)"));
        if (PhotosProxyRouter.getProxyPort() > 0) portIn.setText(String.valueOf(PhotosProxyRouter.getProxyPort()));
        box.addView(portIn);
        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(PhotosI18n.t("Per-App Proxy Router", "Proxy riêng HTTP/SOCKS5"))
                .setView(box)
                .setPositiveButton(PhotosI18n.t("Apply", "Áp dụng"), (d, w) -> {
                    int port = 0;
                    try {
                        port = Integer.parseInt(portIn.getText().toString().trim());
                    } catch (Throwable ignored) {
                    }
                    PhotosProxyRouter.configure(typeIn.getText().toString(), hostIn.getText().toString(), port);
                    rebuildUi();
                })
                .setNegativeButton(PhotosI18n.t("Cancel", "Hủy"), null)
                .create();
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }
}
