package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.zaxor.aurora.AuroraAboutDialog;
import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraThemeStudioDialog;
import app.zaxor.aurora.AuroraTokens;

/**
 * Obsidian Aurora Glass Control Hub for Instagram X0R.
 *
 * Hardened guarantees:
 * - Zero idle CPU (no infinite animators), zero WindowLeaked, zero Activity retention leaks.
 * - Full FLAG_SECURE enforcement when App Lock Shield is active.
 * - 100% bilingual Vietnamese / English with live 3-way language switching, diacritic-free search,
 *   category chips, 1-tap presets, collapsible accordions, interactive App Lock & Proxy studio,
 *   async IO_POOL cache cleaner, non-destructive vaults viewer, and GPL-3.0 §0/§5(d) Licenses modal.
 */
public final class InstagramSettingsDialog {
    private static final int BG_VOID_TOP = 0xFF060914;
    private static final int BG_VOID_MID = 0xFF0B1224;
    private static final int BG_VOID_BOT = 0xFF080D1B;
    private static final int BG_CARD = 0xFF121A2E;
    private static final int BG_ELEVATED = 0xFF17223B;
    private static final int BG_CHIP = 0xFF1E2942;
    private static final int BORDER_GLASS = 0x28FFFFFF;
    private static final int TEXT_PRIMARY = 0xFFF8FAFC;
    private static final int TEXT_SECONDARY = 0xFF94A3B8;
    private static final int TEXT_MUTED = 0xFF64748B;

    private static final WeakHashMap<Activity, AlertDialog> ACTIVE_DIALOGS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, AlertDialog> ACTIVE_CHILD_DIALOGS = new WeakHashMap<>();

    private InstagramSettingsDialog() {
    }

    public static void dismissForActivity(Activity activity) {
        if (activity == null) {
            return;
        }
        dismissSafe(ACTIVE_CHILD_DIALOGS.remove(activity));
        dismissSafe(ACTIVE_DIALOGS.remove(activity));
    }

    private static void dismissSafe(AlertDialog dlg) {
        if (dlg != null) {
            try {
                if (dlg.isShowing()) {
                    dlg.dismiss();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static void show(final Activity activity, final Runnable onDismissCallback) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onDismissCallback != null) {
                onDismissCallback.run();
            }
            return;
        }
        dismissForActivity(activity);
        InstagramSettings.init(activity);
        InstagramLogger.init(activity);

        final HubState state = new HubState();
        final AuroraConfig initCfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette initPal = AuroraTokens.resolve(activity, true, initCfg, brandSpec(activity));
        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(AuroraGraphics.makeCanvasBackground(initPal));
        AuroraMotion.applySafeSystemBarInsets(root, 0, 0, 0, 680);

        final AlertDialog dialog = new AlertDialog.Builder(activity,
                initPal.dark ? android.R.style.Theme_DeviceDefault_Dialog_NoActionBar
                        : android.R.style.Theme_DeviceDefault_Light_Dialog_NoActionBar)
                .setView(root)
                .create();

        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface d) {
                ACTIVE_DIALOGS.remove(activity);
                dismissSafe(ACTIVE_CHILD_DIALOGS.remove(activity));
                if (onDismissCallback != null) {
                    onDismissCallback.run();
                }
            }
        });

        renderHub(activity, root, dialog, state);
        ACTIVE_DIALOGS.put(activity, dialog);
        try {
            if (InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked()) {
                ACTIVE_DIALOGS.remove(activity);
                InstagramRuntime.enforceAppLockOverlay(activity);
                return;
            }
            Window w = dialog.getWindow();
            if (w != null) {
                AuroraMotion.applyWindowChrome(w, initPal, initCfg);
                InstagramRuntime.applySecureFlagPolicy(w);
                AuroraComponents.registerSecureHost(activity,
                    InstagramSettings.isAppLockEnforced() || InstagramSettings.isAppLockSecureShieldEnabled());
            }
            dialog.show();
            if (w != null) {
                w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                w.setBackgroundDrawable(AuroraGraphics.makeCanvasBackground(initPal));
            }
        } catch (Throwable t) {
            ACTIVE_DIALOGS.remove(activity);
            InstagramLogger.error("SettingsDialog show failed", t);
            if (onDismissCallback != null) {
                onDismissCallback.run();
            }
        }
    }

    private static AuroraTokens.BrandSpec brandSpec(Activity activity) {
        boolean vi = InstagramI18n.isVietnamese();
        String hostVer = AuroraHubChrome.resolveHostVersion(activity);
        String[] changelog = vi
                ? new String[]{
                        "Hệ giao diện tương lai Aurora X0R: 14 chủ đề, 0.25× AGSL Aurora, Vòng Bento & 5 chế độ hiệu năng",
                        "Nút gạt lò xo phát sáng Aurora, bộ lọc thông minh Đang tắt / ★ Yêu thích / ◷ Gần đây",
                        "Kiểm chuẩn tương phản WCAG 2.1 AA cho nền Sáng/Tối/AMOLED & giữ nguyên bảo vệ FLAG_SECURE / PIN PBKDF2",
                        "Hệ sinh thái Instagram X0R: Ẩn danh Story/DM, Chặn quảng cáo, Tải Media HD & Khóa tập trung 24h"
                }
                : new String[]{
                        "Aurora X0R futuristic UI: 14 themes, 0.25× AGSL Aurora, Bento Ring Gauge & 5 Adaptive Perf Modes",
                        "Luminous spring Aurora switches + Smart Filters: Inactive / ★ Favorites / ◷ Recent",
                        "WCAG 2.1 AA contrast across Dark/AMOLED/Light while preserving FLAG_SECURE & PBKDF2 PIN Lock",
                        "Full Instagram X0R suite: Ghost Mode, Ad Blocker, HD Media Downloader & 24h Focus Lock"
                };
        return new AuroraTokens.BrandSpec(
                "Instagram X0R",
                vi ? "Aurora X0R • 100% không cần Root" : "Aurora X0R • 100% Non-Root",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFFEC4899,
                0xFFA855F7,
                0xFF38BDF8,
                "https://github.com/K4Z3X0R/kazexor-patches",
                changelog
        );
    }

    private static AuroraTokens.AuroraPalette activePalette(Activity activity) {
        return AuroraTokens.resolve(activity, true, AuroraConfig.load(activity), brandSpec(activity));
    }

    private static final class HubState {
        String query = "";
        String selectedFilter = "ALL";
        final Set<InstagramPatchFeature.Section> expanded = new HashSet<>();

        HubState() {
            expanded.add(InstagramPatchFeature.Section.PRIVACY);
            expanded.add(InstagramPatchFeature.Section.ADS_AI);
            expanded.add(InstagramPatchFeature.Section.MEDIA);
        }
    }

    private static void renderHub(
            final Activity activity,
            final LinearLayout root,
            final AlertDialog dialog,
            final HubState state
    ) {
        root.removeAllViews();
        final float dp = activity.getResources().getDisplayMetrics().density;
        final AuroraConfig cfg = AuroraConfig.load(activity);
        if (AuroraConfig.hasLanguageModeStored(activity)) {
            String globalLang = AuroraConfig.getLanguageMode(activity);
            if (!globalLang.equals(InstagramSettings.getLanguage())) {
                InstagramSettings.setLanguage(globalLang);
            }
        }
        final AuroraTokens.BrandSpec brand = brandSpec(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, true, cfg, brand);
        final int accent = p.accent;
        final boolean isVi = InstagramI18n.isVietnamese();
        app.zaxor.aurora.AuroraI18n.applyLayoutDirection(root,
                app.zaxor.aurora.AuroraI18n.resolveForAurora(activity, isVi));

        root.setBackground(AuroraGraphics.makeCanvasBackground(p));
        Window w = dialog.getWindow();
        if (w != null) {
            AuroraMotion.applyWindowChrome(w, p, cfg);
            InstagramRuntime.applySecureFlagPolicy(w);
            AuroraComponents.registerSecureHost(activity,
                InstagramSettings.isAppLockEnforced() || InstagramSettings.isAppLockSecureShieldEnabled());
        }

        // 1. Living Aurora Hero Control Dashboard (AGSL / Multi-Orb Mesh)
        LinearLayout heroPad = new LinearLayout(activity);
        heroPad.setOrientation(LinearLayout.VERTICAL);
        heroPad.setPadding(dp(dp, 14), dp(dp, 12), dp(dp, 14), dp(dp, 8));
        View hero = AuroraHubChrome.buildHeroDashboard(
                activity, brand, cfg, p,
                InstagramSettings.getActiveCount(),
                InstagramPatchFeature.values().length,
                isVi,
                () -> renderHub(activity, root, dialog, state),
                dialog::dismiss
        );
        heroPad.addView(hero);
        root.addView(heroPad);

        final TextView subtitle = new TextView(activity);
        subtitle.setVisibility(View.GONE);
        updateHeaderCounter(subtitle);

        // 2. Frosted Aurora Search Bar + 3-Way Language Toggle
        LinearLayout searchWrap = new LinearLayout(activity);
        searchWrap.setOrientation(LinearLayout.HORIZONTAL);
        searchWrap.setGravity(Gravity.CENTER_VERTICAL);
        searchWrap.setPadding(dp(dp, 14), dp(dp, 0), dp(dp, 14), dp(dp, 6));

        final LinearLayout listContainer = new LinearLayout(activity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setPadding(dp(dp, 14), dp(dp, 4), dp(dp, 14), dp(dp, 24));

        final Runnable[] rebuildRef = new Runnable[1];
        LinearLayout searchBar = AuroraComponents.makeSearchBar(activity, p,
                InstagramI18n.t("Tìm tính năng không dấu...", "Search features..."),
                state.query,
                new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                        state.query = s != null ? s.toString() : "";
                        if (rebuildRef[0] != null) rebuildRef[0].run();
                    }
                    @Override public void afterTextChanged(Editable s) { }
                });
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        sbLp.setMarginEnd(dp(dp, 8));
        searchWrap.addView(searchBar, sbLp);

        TextView langBtn = AuroraComponents.makeChip(activity, p, langLabel(), false, p.accent, v ->
                app.zaxor.aurora.AuroraLanguagePickerDialog.show(activity, brand, InstagramSettings.getLanguage(), chosen -> {
                    InstagramSettings.setLanguage(chosen);
                    InstagramRuntime.refreshLocalizedUi(true);
                    renderHub(activity, root, dialog, state);
                }));
        searchWrap.addView(langBtn);
        root.addView(searchWrap);

        // 3. Smart & Category Filter Chips (non-destructive in-place updates; preserves EditText focus & chip scroll)
        HorizontalScrollView chipScroll = new HorizontalScrollView(activity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chipRow = new LinearLayout(activity);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        chipRow.setPadding(dp(dp, 14), dp(dp, 2), dp(dp, 14), dp(dp, 8));
        chipScroll.addView(chipRow);

        final java.util.List<TextView> filterChips = new java.util.ArrayList<>();
        final java.util.List<String> filterKeys = new java.util.ArrayList<>();
        final java.util.List<Integer> filterColors = new java.util.ArrayList<>();
        Runnable refreshChips = () -> {
            for (int i = 0; i < filterChips.size(); i++) {
                boolean sel = filterKeys.get(i).equals(state.selectedFilter);
                int col = filterColors.get(i);
                TextView tv = filterChips.get(i);
                tv.setBackground(AuroraGraphics.makePill(activity, p, sel, true, col));
                tv.setTextColor(sel ? AuroraTokens.pickOnAccent(col) : p.textSecondary);
            }
        };

        Runnable onChipTap = () -> {
            refreshChips.run();
            if (rebuildRef[0] != null) rebuildRef[0].run();
        };
        addFilterChip(activity, p, dp, chipRow, "ALL", InstagramI18n.t("Tất cả", "All"), p.accent, state, filterChips, filterKeys, filterColors, onChipTap);
        addFilterChip(activity, p, dp, chipRow, "ENABLED", InstagramI18n.t("Đang bật", "Active"), p.success, state, filterChips, filterKeys, filterColors, onChipTap);
        addFilterChip(activity, p, dp, chipRow, "INACTIVE", InstagramI18n.t("Đang tắt", "Inactive"), p.accentSecondary, state, filterChips, filterKeys, filterColors, onChipTap);
        addFilterChip(activity, p, dp, chipRow, "FAVORITES", InstagramI18n.t("★ Yêu thích", "★ Favorites"), 0xFFF59E0B, state, filterChips, filterKeys, filterColors, onChipTap);
        addFilterChip(activity, p, dp, chipRow, "RECENTS", InstagramI18n.t("◷ Gần đây", "◷ Recent"), p.info, state, filterChips, filterKeys, filterColors, onChipTap);
        for (InstagramPatchFeature.Section sec : InstagramPatchFeature.Section.values()) {
            addFilterChip(activity, p, dp, chipRow, sec.name(), sec.localizedTitle(), sec.accentColor, state, filterChips, filterKeys, filterColors, onChipTap);
        }
        root.addView(chipScroll);

        // 4. Scrollable Body
        ScrollView bodyScroll = new ScrollView(activity);
        bodyScroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        bodyScroll.addView(listContainer);
        root.addView(bodyScroll);

        rebuildRef[0] = () -> buildBodyContent(activity, p, dp, accent, listContainer, subtitle, state, root, dialog);
        rebuildRef[0].run();
    }

    private static void buildBodyContent(
            final Activity activity,
            final AuroraTokens.AuroraPalette p,
            final float dp,
            final int accent,
            final LinearLayout container,
            final TextView subtitle,
            final HubState state,
            final LinearLayout root,
            final AlertDialog dialog
    ) {
        container.removeAllViews();

        if (InstagramLogger.isSafeMode()) {
            LinearLayout safeCard = new LinearLayout(activity);
            safeCard.setOrientation(LinearLayout.VERTICAL);
            safeCard.setBackground(AuroraGraphics.makeGlassCard(activity, p, true, false, p.danger));
            safeCard.setPadding(dp(dp, 14), dp(dp, 12), dp(dp, 14), dp(dp, 12));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dp(dp, 10);
            safeCard.setLayoutParams(lp);

            TextView warn = new TextView(activity);
            warn.setTextColor(p.danger);
            warn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            warn.setTypeface(Typeface.DEFAULT_BOLD);
            warn.setText(InstagramI18n.t(
                    "Chế độ An toàn đang kích hoạt do phát hiện lỗi khởi động liên tiếp. Mọi bản vá tùy chọn đang tạm nghỉ.",
                    "CrashGuard Safe Mode is active after repeated startup crashes. Optional hooks are paused."
            ));
            safeCard.addView(warn);

            TextView exitSafe = AuroraComponents.makeButton(activity, p,
                    InstagramI18n.t("Thoát chế độ An toàn", "Exit Safe Mode"), 2, v -> {
                        InstagramLogger.clearSafeMode();
                        InstagramRuntime.refreshLocalizedUi(false);
                        renderHub(activity, root, dialog, state);
                    });
            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            btnLp.topMargin = dp(dp, 8);
            exitSafe.setLayoutParams(btnLp);
            safeCard.addView(exitSafe);
            container.addView(safeCard);
        }

        if (state.query.trim().isEmpty() && "ALL".equals(state.selectedFilter)) {
            LinearLayout topCard = new LinearLayout(activity);
            topCard.setOrientation(LinearLayout.VERTICAL);
            topCard.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));
            topCard.setPadding(dp(dp, 14), dp(dp, 12), dp(dp, 14), dp(dp, 12));
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardLp.bottomMargin = dp(dp, 12);
            topCard.setLayoutParams(cardLp);

            TextView presetTitle = new TextView(activity);
            presetTitle.setText(InstagramI18n.t("BỘ CẤU HÌNH NHANH 1 CHẠM", "1-TAP QUICK PRESETS"));
            presetTitle.setTextColor(p.accentInk);
            presetTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            presetTitle.setTypeface(Typeface.DEFAULT_BOLD);
            topCard.addView(presetTitle);

            LinearLayout presetRow = new LinearLayout(activity);
            presetRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            prLp.topMargin = dp(dp, 8);
            prLp.bottomMargin = dp(dp, 10);
            presetRow.setLayoutParams(prLp);

            addPresetBtn(activity, p, dp, presetRow, "ghost", InstagramI18n.t("Ẩn danh", "Ghost"), 0xFFF43F5E, root, dialog, state);
            addPresetBtn(activity, p, dp, presetRow, "clean", InstagramI18n.t("Sạch sẽ", "Clean"), 0xFFFB923C, root, dialog, state);
            addPresetBtn(activity, p, dp, presetRow, "creator", InstagramI18n.t("Sáng tạo", "Creator"), 0xFF2DD4BF, root, dialog, state);
            addPresetBtn(activity, p, dp, presetRow, "focus", InstagramI18n.t("Tập trung", "Focus"), 0xFF34D399, root, dialog, state);
            topCard.addView(presetRow);
            if (lastPresetUndoJson != null && !lastPresetUndoJson.isEmpty()) {
                TextView undoBtn = makePillButton(activity, dp,
                        InstagramI18n.t("Hoàn tác bộ cấu hình vừa áp dụng", "Undo last preset"),
                        BG_ELEVATED, 0xFFFBBF24);
                GradientDrawable ubg = makeGlassCard(dp, BG_ELEVATED, 12);
                ubg.setStroke(dp(dp, 1), 0xFFFBBF24);
                undoBtn.setBackground(ubg);
                undoBtn.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                ulp.bottomMargin = dp(dp, 8);
                undoBtn.setLayoutParams(ulp);
                undoBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String snap = lastPresetUndoJson;
                        if (snap != null && InstagramSettings.importJson(snap)) {
                            lastPresetUndoJson = null;
                            InstagramRuntime.refreshLocalizedUi(false);
                            renderHub(activity, root, dialog, state);
                            toast(activity, InstagramI18n.t("Đã hoàn tác về cấu hình trước đó.", "Reverted to previous configuration."));
                        } else {
                            lastPresetUndoJson = null;
                            renderHub(activity, root, dialog, state);
                        }
                    }
                });
                topCard.addView(undoBtn);
            }

            addDirectSwitchRow(
                    activity, p, dp, topCard,
                    InstagramI18n.t("Tạm dừng toàn bộ bản vá", "Master Pause"),
                    InstagramI18n.t("Khôi phục tạm thời hành vi gốc (không bỏ qua Khóa PIN hoặc Khóa tập trung).", "Temporarily restore stock behavior (never bypasses PIN Lock or Focus Lock)."),
                    InstagramSettings.isMasterPausedOnly(),
                    (swView, checked) -> {
                        if (!InstagramSettings.setMasterPaused(checked)) {
                            swView.setCheckedImmediate(!checked);
                            toast(activity, InstagramI18n.t(
                                    "Không thể tạm dừng khi Khóa PIN hoặc Khóa tập trung đang bật.",
                                    "Cannot pause while PIN Lock or Focus Lock is active."
                            ));
                            return;
                        }
                        updateHeaderCounter(subtitle);
                        InstagramRuntime.refreshLocalizedUi(false);
                    }
            );

            addDirectSwitchRow(
                    activity, p, dp, topCard,
                    InstagramI18n.t("Hiện nút nổi X0R góc trên", "Show floating X0R quick pill"),
                    InstagramI18n.t("Tắt đi nếu bạn muốn mở cài đặt từ Cài đặt gốc hoặc lối tắt.", "Turn off if you prefer launching via Settings or shortcut."),
                    InstagramSettings.isFloatingPillVisible(),
                    (swView, checked) -> {
                        InstagramSettings.setFloatingPillVisible(checked);
                        InstagramRuntime.refreshLocalizedUi(false);
                    }
            );

            container.addView(topCard);
        }

        // Group matching features by Section
        String foldedQuery = InstagramI18n.fold(state.query.trim());
        Set<String> favSet = "FAVORITES".equals(state.selectedFilter) ? AuroraConfig.getFavorites(activity) : null;
        List<String> recentList = "RECENTS".equals(state.selectedFilter) ? AuroraConfig.getRecents(activity) : null;
        Map<InstagramPatchFeature.Section, List<InstagramPatchFeature>> grouped = new EnumMap<>(InstagramPatchFeature.Section.class);
        for (InstagramPatchFeature f : InstagramPatchFeature.values()) {
            boolean isSmart = "ALL".equals(state.selectedFilter) || "ENABLED".equals(state.selectedFilter)
                    || "INACTIVE".equals(state.selectedFilter) || "FAVORITES".equals(state.selectedFilter)
                    || "RECENTS".equals(state.selectedFilter);
            if (!isSmart && !f.section.name().equals(state.selectedFilter)) {
                continue;
            }
            if ("ENABLED".equals(state.selectedFilter) && !InstagramSettings.isActive(f)) {
                continue;
            }
            if ("INACTIVE".equals(state.selectedFilter) && InstagramSettings.isActive(f)) {
                continue;
            }
            if ("FAVORITES".equals(state.selectedFilter) && (favSet == null || !favSet.contains(f.id))) {
                continue;
            }
            if ("RECENTS".equals(state.selectedFilter) && (recentList == null || !recentList.contains(f.id))) {
                continue;
            }
            if (!foldedQuery.isEmpty()) {
                String trTitle = app.zaxor.aurora.AuroraI18n.translateEnToTr(f.titleEn);
                String trDesc = app.zaxor.aurora.AuroraI18n.translateEnToTr(f.descEn);
                boolean match = InstagramI18n.containsFolded(f.titleVi, foldedQuery)
                        || InstagramI18n.containsFolded(f.titleEn, foldedQuery)
                        || InstagramI18n.containsFolded(trTitle, foldedQuery)
                        || InstagramI18n.containsFolded(f.descVi, foldedQuery)
                        || InstagramI18n.containsFolded(f.descEn, foldedQuery)
                        || InstagramI18n.containsFolded(trDesc, foldedQuery)
                        || InstagramI18n.containsFolded(f.id, foldedQuery);
                if (!match) {
                    continue;
                }
            }
            List<InstagramPatchFeature> list = grouped.get(f.section);
            if (list == null) {
                list = new ArrayList<>();
                grouped.put(f.section, list);
            }
            list.add(f);
        }

        Locale uiLocale = InstagramI18n.isVietnamese()
                ? new Locale("vi", "VN")
                : (InstagramI18n.isTurkish() ? Locale.forLanguageTag("tr") : Locale.US);

        if (grouped.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setTextColor(p.textSecondary);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(dp, 16), dp(dp, 28), dp(dp, 16), dp(dp, 28));
            empty.setText(InstagramI18n.t("Không tìm thấy tính năng phù hợp.", "No matching features found."));
            container.addView(empty);
        } else {
            boolean forceExpand = !foldedQuery.isEmpty() || !"ALL".equals(state.selectedFilter);
            for (final InstagramPatchFeature.Section sec : InstagramPatchFeature.Section.values()) {
                final List<InstagramPatchFeature> items = grouped.get(sec);
                if (items == null || items.isEmpty()) {
                    continue;
                }
                boolean isOpen = forceExpand || state.expanded.contains(sec);

                LinearLayout secCard = new LinearLayout(activity);
                secCard.setOrientation(LinearLayout.VERTICAL);
                secCard.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));
                LinearLayout.LayoutParams secLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                secLp.bottomMargin = dp(dp, 10);
                secCard.setLayoutParams(secLp);

                LinearLayout secHeader = new LinearLayout(activity);
                secHeader.setOrientation(LinearLayout.HORIZONTAL);
                secHeader.setGravity(Gravity.CENTER_VERTICAL);
                secHeader.setPadding(dp(dp, 14), dp(dp, 12), dp(dp, 14), dp(dp, 12));

                View dot = new View(activity);
                GradientDrawable dotBg = new GradientDrawable();
                dotBg.setShape(GradientDrawable.OVAL);
                dotBg.setColor(sec.accentColor);
                dot.setBackground(dotBg);
                LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(dp, 9), dp(dp, 9));
                dotLp.setMarginEnd(dp(dp, 10));
                dot.setLayoutParams(dotLp);
                secHeader.addView(dot);

                TextView secTitle = new TextView(activity);
                secTitle.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                secTitle.setText(sec.localizedTitle().toUpperCase(uiLocale));
                secTitle.setTextColor(p.textPrimary);
                secTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                secTitle.setTypeface(Typeface.DEFAULT_BOLD);
                secHeader.addView(secTitle);

                final TextView countBadge = new TextView(activity);
                updateSectionCounter(countBadge, items);
                countBadge.setTextColor(p.accentInk);
                countBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                countBadge.setTypeface(Typeface.DEFAULT_BOLD);
                countBadge.setPadding(dp(dp, 8), dp(dp, 2), dp(dp, 8), dp(dp, 2));
                countBadge.setBackground(AuroraGraphics.makePill(activity, p, false, false, p.accent));
                secHeader.addView(countBadge);

                TextView chev = new TextView(activity);
                chev.setText(isOpen ? " \u25BE" : " \u25B8");
                chev.setTextColor(p.textSecondary);
                chev.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                secHeader.addView(chev);

                secHeader.setOnClickListener(v -> {
                    if (state.expanded.contains(sec)) {
                        state.expanded.remove(sec);
                    } else {
                        state.expanded.add(sec);
                    }
                    buildBodyContent(activity, p, dp, accent, container, subtitle, state, root, dialog);
                });
                secCard.addView(secHeader);

                if (isOpen) {
                    for (final InstagramPatchFeature f : items) {
                        addFeatureRow(activity, p, dp, secCard, f, items, countBadge, subtitle, root, dialog, state);
                    }
                }
                container.addView(secCard);
            }
        }

        // Interactive Power Tools & Legal Section
        if (state.query.trim().isEmpty()) {
            addToolsFooter(activity, p, dp, container, root, dialog, state);
        }
    }

    private static void updateSectionCounter(TextView badge, List<InstagramPatchFeature> items) {
        int activeInSec = 0;
        for (InstagramPatchFeature f : items) {
            if (InstagramSettings.isActive(f)) {
                activeInSec++;
            }
        }
        badge.setText(activeInSec + "/" + items.size());
    }

    private static void addFeatureRow(
            final Activity activity,
            final AuroraTokens.AuroraPalette p,
            float dp,
            LinearLayout parent,
            final InstagramPatchFeature feature,
            final List<InstagramPatchFeature> sectionItems,
            final TextView sectionBadge,
            final TextView subtitle,
            final LinearLayout root,
            final AlertDialog dialog,
            final HubState state
    ) {
        View divider = new View(activity);
        divider.setBackgroundColor(p.divider);
        parent.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(dp, 14), dp(dp, 10), dp(dp, 14), dp(dp, 10));

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        String badgeTag = !feature.isToggleable()
                ? InstagramI18n.t(" [Tích hợp sẵn]", " [Build-time]")
                : (feature.restartRequired ? InstagramI18n.t(" [Khởi động lại]", " [Restart]") : "");

        TextView titleTv = new TextView(activity);
        titleTv.setText(feature.localizedTitle() + badgeTag);
        titleTv.setTextColor(p.textPrimary);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(titleTv);

        TextView descTv = new TextView(activity);
        descTv.setText(feature.localizedDesc());
        descTv.setTextColor(p.textSecondary);
        descTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        descTv.setPadding(0, dp(dp, 2), dp(dp, 8), 0);
        textCol.addView(descTv);
        row.addView(textCol);

        View star = AuroraHubChrome.makeFavoriteStarButton(activity, p, feature.id, () -> {
            if ("FAVORITES".equals(state.selectedFilter)) {
                renderHub(activity, root, dialog, state);
            }
        });
        LinearLayout.LayoutParams starLp = new LinearLayout.LayoutParams(dp(dp, 48), dp(dp, 48));
        starLp.setMarginEnd(dp(dp, 2));
        row.addView(star, starLp);

        if (feature.isToggleable()) {
            final AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(activity, p,
                    InstagramSettings.isFeatureEnabled(feature));
            sw.setContentDescription(feature.localizedTitle());
            sw.setOnCheckedChangeListener((swView, isChecked) -> {
                AuroraConfig.recordRecent(activity, feature.id);
                if (feature == InstagramPatchFeature.APP_BIOMETRIC_LOCK && isChecked && !InstagramSettings.hasPinConfigured()) {
                    sw.setCheckedImmediate(false);
                    showSecurityAndProxyModal(activity, root, dialog, state);
                    return;
                }
                if (feature == InstagramPatchFeature.APP_BIOMETRIC_LOCK && !isChecked && InstagramSettings.hasPinConfigured()) {
                    sw.setCheckedImmediate(true);
                    EditText curPinIn = new EditText(activity);
                    curPinIn.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
                    curPinIn.setHint(InstagramI18n.t("Nhập mã PIN hiện tại", "Enter current PIN"));
                    showChildDialog(activity, new AlertDialog.Builder(activity,
                            p.dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                            .setTitle(InstagramI18n.t("Xác nhận tắt Khóa PIN", "Confirm Disabling PIN Lock"))
                            .setView(curPinIn)
                            .setPositiveButton(InstagramI18n.t("Xác nhận", "Confirm"), (d, which) -> {
                                if (InstagramSettings.verifyPin(curPinIn.getText().toString().trim())) {
                                    InstagramSettings.setFeatureEnabled(feature, false);
                                    sw.setChecked(false);
                                    updateHeaderCounter(subtitle);
                                    updateSectionCounter(sectionBadge, sectionItems);
                                    InstagramRuntime.refreshLocalizedUi(false);
                                    if (dialog.getWindow() != null) {
                                        InstagramRuntime.applySecureFlagPolicy(dialog.getWindow());
                                    }
                                } else {
                                    toast(activity, InstagramI18n.t("Mã PIN không đúng.", "Incorrect PIN."));
                                }
                            })
                            .setNegativeButton(InstagramI18n.t("Hủy", "Cancel"), null)
                            .create());
                    return;
                }
                boolean ok = InstagramSettings.setFeatureEnabled(feature, isChecked);
                if (!ok) {
                    sw.setCheckedImmediate(!isChecked);
                    toast(activity, InstagramI18n.t(
                            "Đang trong thời gian Khóa tập trung 24 giờ, không thể tắt sớm.",
                            "Focus Lock cooldown is active; cannot disable early."
                    ));
                    return;
                }
                updateHeaderCounter(subtitle);
                updateSectionCounter(sectionBadge, sectionItems);
                if (feature == InstagramPatchFeature.ACCENT_COLOR_STUDIO
                        || feature == InstagramPatchFeature.CLEAR_MEDIA_CACHE_TOOL) {
                    InstagramRuntime.refreshLocalizedUi(false);
                    renderHub(activity, root, dialog, state);
                } else {
                    InstagramRuntime.refreshLocalizedUi(false);
                    if (dialog.getWindow() != null) {
                        InstagramRuntime.applySecureFlagPolicy(dialog.getWindow());
                    }
                }
            });
            row.setOnClickListener(v -> sw.toggle());
            row.addView(sw);
        } else {
            boolean applied = InstagramSettings.isApplied(feature);
            TextView pill = makePillButton(
                    activity, dp,
                    applied ? InstagramI18n.t("Đã vá", "Applied") : InstagramI18n.t("Chưa vá", "Not patched"),
                    applied ? AuroraTokens.withAlpha(p.success, p.dark ? 45 : 30) : p.chipBg,
                    applied ? p.success : p.textMuted
            );
            row.addView(pill);
        }
        parent.addView(row);
    }

    private static void addToolsFooter(
            final Activity activity,
            final AuroraTokens.AuroraPalette p,
            float dp,
            LinearLayout container,
            final LinearLayout root,
            final AlertDialog dialog,
            final HubState state
    ) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, false, 0));
        card.setPadding(dp(dp, 14), dp(dp, 12), dp(dp, 14), dp(dp, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(dp, 4);
        card.setLayoutParams(lp);

        TextView heading = new TextView(activity);
        heading.setText(InstagramI18n.t("CÔNG CỤ CHUYÊN SÂU & BẢN QUYỀN", "POWER TOOLS & LEGAL"));
        heading.setTextColor(p.accentInk);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(heading);

        addToolAction(activity, p, dp, card,
                InstagramI18n.t("Aurora X0R Theme & Performance Studio", "Aurora X0R Theme & Performance Studio"),
                InstagramI18n.t("14 chủ đề, 0.25× AGSL Aurora, Kính mờ, Màu tùy biến & 5 chế độ hiệu năng", "14 themes, 0.25× AGSL Aurora, Glass, Custom Colors & 5 Adaptive Perf Modes"),
                () -> AuroraThemeStudioDialog.show(activity, brandSpec(activity), InstagramI18n.isVietnamese(),
                        () -> renderHub(activity, root, dialog, state)));

        addToolAction(activity, p, dp, card,
                InstagramI18n.t("Khóa PIN, Khiên đa nhiệm & Proxy", "PIN Lock, Recents Shield & Proxy"),
                InstagramI18n.t("Cấu hình mã PIN PBKDF2, cờ chống chụp đa nhiệm và máy chủ HTTP/SOCKS5", "Configure PBKDF2 PIN, recents FLAG_SECURE shield, and HTTP/SOCKS5 proxy"),
                () -> showSecurityAndProxyModal(activity, root, dialog, state));

        addToolAction(activity, p, dp, card,
                InstagramI18n.t("Cấu hình Tên miền chia sẻ & Tiêu đề", "Sharing Domain & Home Header"),
                InstagramSettings.getCustomShareDomain() + " • " + InstagramSettings.getCustomHomeHeader(),
                () -> showDomainAndHeaderModal(activity, root, dialog, state));

        addToolAction(activity, p, dp, card,
                InstagramI18n.t("Màu nhấn, Giảm sáng & Khóa tập trung", "Accent Color, Night Dimmer & Focus Lock"),
                InstagramSettings.getAccentHex() + " • " + InstagramI18n.t("Hạn mức ", "Limit ") + InstagramSettings.getConsciousLimitMinutes() + "m",
                () -> showDisplayAndFocusModal(activity, root, dialog, state));

        addToolAction(activity, p, dp, card,
                InstagramI18n.t("Kho cục bộ & Thống kê ngoại tuyến", "Local Vaults & Offline Insights"),
                InstagramAppearanceAndSystemHelpers.getOfflineUsageSummary(),
                () -> showVaultsModal(activity));

        addToolAction(activity, p, dp, card,
                InstagramI18n.t("Ghi đè cờ MobileConfig (JSON)", "MobileConfig Overrides (JSON)"),
                InstagramI18n.t("Chỉnh sửa bảng ghi đè tham số boolean/long/double/string cục bộ", "Edit portable local boolean/long/double/string override table"),
                () -> showMobileConfigModal(activity));

        if (InstagramSettings.isActive(InstagramPatchFeature.CLEAR_MEDIA_CACHE_TOOL)) {
            addToolAction(activity, p, dp, card,
                    InstagramI18n.t("Dọn bộ nhớ đệm ảnh và video", "Clear Media & ExoPlayer Cache"),
                    InstagramI18n.t("Chạy trên luồng nền, không mất phiên đăng nhập", "Runs asynchronously without touching login data"),
                    () -> {
                        toast(activity, InstagramI18n.t("Đang dọn bộ nhớ đệm...", "Cleaning media caches..."));
                        InstagramMediaAndCreationHelpers.clearMediaCachesAsync(activity, null);
                    });
        }

        addToolAction(activity, p, dp, card,
                InstagramI18n.t("Sao lưu / Khôi phục cấu hình (JSON)", "Backup / Restore Settings (JSON)"),
                InstagramI18n.t("Xuất và nhập an toàn theo danh sách trắng, ẩn sạch khóa nhạy cảm", "Allowlisted export/import with strict secret redaction"),
                () -> showBackupRestoreModal(activity, root, dialog, state));

        addToolAction(activity, p, dp, card,
                InstagramI18n.t("Chẩn đoán & Nhật ký CrashGuard", "Diagnostics & CrashGuard Log"),
                InstagramI18n.t("Xem trạng thái hoạt động và sao chép nhật ký lỗi", "Inspect runtime status and copy bounded diagnostics"),
                () -> showDiagnosticsModal(activity));

        addToolAction(activity, p, dp, card,
                InstagramI18n.t("Hồ sơ nhanh X0R & Điều khiển Wave T", "Quick X0R Profiles & Wave T Controls"),
                InstagramI18n.t("Chuyển hồ sơ 1 chạm, hạn mức Reels, từ khóa ẩn, đồng hồ Tin & tim", "One-tap profiles, Reels budget, mute keywords, Story time & Like style"),
                () -> showQuickProfilesAndWaveTModal(activity, root, dialog, state));

        addToolAction(activity, p, dp, card,
                InstagramI18n.t("Két Tin nhắn thu hồi & Đoạn chat ẩn", "Private Unsent DMs & Hidden Vault"),
                InstagramI18n.t("Xem tin nhắn đã thu hồi cục bộ, đoạn chat ẩn & dọn sạch 1 chạm", "Inspect locally archived unsent DMs, hidden chats & one-tap wipe"),
                () -> showPrivateDmVaultModal(activity));

        addToolAction(activity, p, dp, card,
                InstagramI18n.t("Két ngoại tuyến, Dung lượng & Trung tâm X0R", "Offline Vaults, Storage & Instagram X0R Hub"),
                InstagramI18n.t("Xem sức khỏe Hook, dung lượng bộ đệm, két bài lưu, tim Tin & bộ sưu tập", "Inspect Hook Health, cache breakdown, offline bookmarks, story likes & collections"),
                () -> showWaveOHubModal(activity));

        addToolAction(activity, p, dp, card,
                InstagramI18n.t("Thông tin, Nhật ký & Mã nguồn mở", "About, Changelog & Open-Source"),
                InstagramI18n.t("Thông số trực tiếp, nhật ký thay đổi & ghi công GPL-3.0", "Live metrics, integrated changelog & GPL-3.0 attribution"),
                () -> AuroraAboutDialog.show(activity, brandSpec(activity),
                        InstagramSettings.getActiveCount(), InstagramPatchFeature.values().length,
                        InstagramI18n.isVietnamese()));

        addToolAction(activity, p, dp, card,
                InstagramI18n.t("Giấy phép mã nguồn mở (GPLv3 / MIT / Apache-2.0)", "Open-Source Licenses (GPLv3 / MIT / Apache-2.0)"),
                InstagramI18n.t("Thông báo pháp lý GPL-3.0 §0 & ghi công hệ sinh thái nguồn mở", "GPL-3.0 §0 legal notice & upstream ecosystem attributions"),
                () -> showLicensesModal(activity));

        addToolAction(activity, p, dp, card,
                InstagramI18n.t("Khôi phục mặc định toàn bộ", "Reset All to Defaults"),
                InstagramI18n.t("Đưa tất cả công tắc về trạng thái ban đầu (giữ nguyên Khóa PIN)", "Restore default switch values (preserves PIN Lock)"),
                () -> showResetConfirmModal(activity, root, dialog, state));

        container.addView(card);
    }

    // ── Interactive Modals ─────────────────────────────────────────────────────

    private static void showSecurityAndProxyModal(
            final Activity activity, final LinearLayout root, final AlertDialog parentDlg, final HubState state
    ) {
        LinearLayout box = makeModalBody(activity);
        final boolean hasPin = InstagramSettings.hasPinConfigured();
        final EditText curPinIn = hasPin ? addModalField(activity, box,
                InstagramI18n.t("Mã PIN hiện tại (bắt buộc khi đổi PIN / giảm bảo mật)", "Current PIN (required to change PIN / weaken lock)"),
                "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD) : null;
        final EditText pinIn = addModalField(activity, box,
                InstagramI18n.t("Đặt / Đổi mã PIN (4–16 chữ số, để trống nếu giữ nguyên)", "Set / Change PIN (4–16 digits, blank to keep)"),
                "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        final EditText graceIn = addModalField(activity, box,
                InstagramI18n.t("Thời gian miễn hỏi lại PIN (giây)", "Unlock grace window (seconds)"),
                String.valueOf(InstagramSettings.getAppLockGraceSeconds()), InputType.TYPE_CLASS_NUMBER);

        final Switch shieldSw = new Switch(activity);
        shieldSw.setText(InstagramI18n.t("Che màn hình đa nhiệm (FLAG_SECURE)", "Hide Recents preview (FLAG_SECURE)"));
        shieldSw.setChecked(InstagramSettings.isAppLockSecureShieldEnabled());
        box.addView(shieldSw);

        final Switch bioSw = new Switch(activity);
        bioSw.setText(InstagramI18n.t("Cho phép mở bằng sinh trắc học mạnh (Biometric Strong)", "Allow Strong Biometric unlock (opt-in)"));
        bioSw.setChecked(InstagramSettings.isAppLockBiometricsAllowed());
        box.addView(bioSw);

        final EditText proxyTypeIn = addModalField(activity, box,
                InstagramI18n.t("Loại Proxy (HTTP hoặc SOCKS5)", "Proxy type (HTTP or SOCKS5)"),
                InstagramSettings.getProxyType(), InputType.TYPE_CLASS_TEXT);
        final EditText proxyHostIn = addModalField(activity, box,
                InstagramI18n.t("Máy chủ Proxy (để trống để tắt)", "Proxy host (blank to disable)"),
                InstagramSettings.getProxyHost(), InputType.TYPE_CLASS_TEXT);
        final EditText proxyPortIn = addModalField(activity, box,
                InstagramI18n.t("Cổng Proxy (1–65535)", "Proxy port (1–65535)"),
                InstagramSettings.getProxyPort() > 0 ? String.valueOf(InstagramSettings.getProxyPort()) : "",
                InputType.TYPE_CLASS_NUMBER);

        ScrollView scrollWrap = new ScrollView(activity);
        scrollWrap.addView(box);

        AlertDialog.Builder b = new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(InstagramI18n.t("Khóa PIN & Proxy riêng", "PIN App Lock & Proxy"))
                .setView(scrollWrap)
                .setPositiveButton(InstagramI18n.t("Lưu", "Save"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        String newPin = pinIn.getText().toString().trim();
                        int curGrace = InstagramSettings.getAppLockGraceSeconds();
                        int nextGrace = curGrace;
                        try {
                            nextGrace = Integer.parseInt(graceIn.getText().toString().trim());
                        } catch (Throwable ignored) {
                        }
                        boolean needsPinVerify = hasPin && (!newPin.isEmpty()
                                || nextGrace > curGrace
                                || (InstagramSettings.isAppLockSecureShieldEnabled() && !shieldSw.isChecked())
                                || (InstagramSettings.isAppLockBiometricsAllowed() != bioSw.isChecked()));
                        if (needsPinVerify) {
                            String curPin = curPinIn != null ? curPinIn.getText().toString().trim() : "";
                            if (!InstagramSettings.verifyPin(curPin)) {
                                toast(activity, InstagramI18n.t("Cần nhập đúng mã PIN hiện tại để thay đổi bảo mật.", "Current PIN is required to modify lock settings."));
                                return;
                            }
                        }
                        if (!newPin.isEmpty()) {
                            if (!InstagramSettings.setPin(newPin)) {
                                toast(activity, InstagramI18n.t("Mã PIN phải dài 4–16 chữ số.", "PIN must be 4–16 digits."));
                                return;
                            }
                            InstagramSettings.setFeatureEnabled(InstagramPatchFeature.APP_BIOMETRIC_LOCK, true);
                        }
                        InstagramSettings.setAppLockGraceSeconds(nextGrace);
                        InstagramSettings.setAppLockSecureShieldEnabled(shieldSw.isChecked());
                        InstagramSettings.setAppLockBiometricsAllowed(bioSw.isChecked());

                        String host = proxyHostIn.getText().toString().trim();
                        int port = 0;
                        try {
                            String pStr = proxyPortIn.getText().toString().trim();
                            if (!pStr.isEmpty()) {
                                port = Integer.parseInt(pStr);
                            }
                        } catch (Throwable ignored) {
                        }
                        if (!InstagramSettings.setProxyConfig(proxyTypeIn.getText().toString().trim(), host, port)) {
                            toast(activity, InstagramI18n.t("Địa chỉ hoặc cổng Proxy không hợp lệ.", "Invalid proxy host or port."));
                            return;
                        }
                        InstagramRuntime.refreshLocalizedUi(false);
                        if (parentDlg.getWindow() != null) {
                            InstagramRuntime.applySecureFlagPolicy(parentDlg.getWindow());
                        }
                        renderHub(activity, root, parentDlg, state);
                        toast(activity, InstagramI18n.t("Đã lưu bảo mật & Proxy.", "Security & Proxy saved."));
                    }
                })
                .setNegativeButton(InstagramI18n.t("Đóng", "Cancel"), null);

        if (InstagramSettings.hasPinConfigured()) {
            b.setNeutralButton(InstagramI18n.t("Xóa PIN", "Clear PIN"), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface d, int w) {
                    EditText curPinIn = new EditText(activity);
                    curPinIn.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
                    curPinIn.setHint(InstagramI18n.t("Nhập mã PIN hiện tại để xóa", "Enter current PIN to clear"));
                    showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                            .setTitle(InstagramI18n.t("Xác nhận xóa PIN", "Confirm Clear PIN"))
                            .setView(curPinIn)
                            .setPositiveButton(InstagramI18n.t("Xóa PIN", "Clear PIN"), new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface d2, int w2) {
                                    if (InstagramSettings.verifyPin(curPinIn.getText().toString().trim())) {
                                        InstagramSettings.clearPin();
                                        InstagramRuntime.refreshLocalizedUi(false);
                                        if (parentDlg.getWindow() != null) {
                                            InstagramRuntime.applySecureFlagPolicy(parentDlg.getWindow());
                                        }
                                        renderHub(activity, root, parentDlg, state);
                                        toast(activity, InstagramI18n.t("Đã gỡ mã PIN.", "PIN removed."));
                                    } else {
                                        toast(activity, InstagramI18n.t("Mã PIN không đúng.", "Incorrect PIN."));
                                    }
                                }
                            })
                            .setNegativeButton(InstagramI18n.t("Hủy", "Cancel"), null)
                            .create());
                }
            });
        }
        showChildDialog(activity, b.create());
    }

    private static void showDomainAndHeaderModal(
            final Activity activity, final LinearLayout root, final AlertDialog parentDlg, final HubState state
    ) {
        LinearLayout box = makeModalBody(activity);
        final EditText domIn = addModalField(activity, box,
                InstagramI18n.t("Tên miền thay thế khi chia sẻ", "Custom sharing domain"),
                InstagramSettings.getCustomShareDomain(), InputType.TYPE_CLASS_TEXT);
        final EditText hdrIn = addModalField(activity, box,
                InstagramI18n.t("Tiêu đề trang chủ tùy chỉnh", "Custom Home header text"),
                InstagramSettings.getCustomHomeHeader(), InputType.TYPE_CLASS_TEXT);
        final EditText tabsIn = addModalField(activity, box,
                InstagramI18n.t("Ẩn thẻ thanh điều hướng (vd: reels,explore,create)", "Hidden nav tabs CSV (e.g. reels,explore,create)"),
                InstagramSettings.getHiddenTabsCsv(), InputType.TYPE_CLASS_TEXT);
        final EditText defTabIn = addModalField(activity, box,
                InstagramI18n.t("Thẻ mở mặc định (feed, direct, explore, reels, profile)", "Default startup tab (feed, direct, explore, reels, profile)"),
                InstagramSettings.getDefaultTab(), InputType.TYPE_CLASS_TEXT);

        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(InstagramI18n.t("Chia sẻ, Tiêu đề & Thanh điều hướng", "Share Domain, Header & Tabs"))
                .setView(box)
                .setPositiveButton(InstagramI18n.t("Lưu", "Save"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        if (!InstagramSettings.setCustomShareDomain(domIn.getText().toString())) {
                            toast(activity, InstagramI18n.t("Tên miền không hợp lệ.", "Invalid sharing domain."));
                            return;
                        }
                        InstagramSettings.setCustomHomeHeader(hdrIn.getText().toString());
                        InstagramSettings.setHiddenTabsCsv(tabsIn.getText().toString());
                        InstagramSettings.setDefaultTab(defTabIn.getText().toString());
                        InstagramRuntime.refreshLocalizedUi(false);
                        renderHub(activity, root, parentDlg, state);
                        toast(activity, InstagramI18n.t("Đã lưu cấu hình.", "Settings saved."));
                    }
                })
                .setNegativeButton(InstagramI18n.t("Đóng", "Cancel"), null)
                .create());
    }

    private static void showDisplayAndFocusModal(
            final Activity activity, final LinearLayout root, final AlertDialog parentDlg, final HubState state
    ) {
        LinearLayout box = makeModalBody(activity);
        final EditText accentIn = addModalField(activity, box,
                InstagramI18n.t("Mã màu nhấn (#RRGGBB)", "Accent hex color (#RRGGBB)"),
                InstagramSettings.getAccentHex(), InputType.TYPE_CLASS_TEXT);
        final EditText dimIn = addModalField(activity, box,
                InstagramI18n.t("Độ tối lọc ánh sáng xanh (0–180)", "Night dimmer intensity (0–180)"),
                String.valueOf(InstagramSettings.getNightDimmerAlpha()), InputType.TYPE_CLASS_NUMBER);
        final EditText limIn = addModalField(activity, box,
                InstagramI18n.t("Hạn mức Cổng tỉnh táo (phút/ngày)", "Conscious Gate limit (minutes/day)"),
                String.valueOf(InstagramSettings.getConsciousLimitMinutes()), InputType.TYPE_CLASS_NUMBER);

        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(InstagramI18n.t("Hiển thị & Khóa tập trung", "Display & Focus Lock"))
                .setView(box)
                .setPositiveButton(InstagramI18n.t("Lưu", "Save"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        if (!InstagramSettings.setAccentHex(accentIn.getText().toString())) {
                            toast(activity, InstagramI18n.t("Mã màu phải đúng dạng #RRGGBB.", "Accent must match #RRGGBB."));
                            return;
                        }
                        try {
                            InstagramSettings.setNightDimmerAlpha(Integer.parseInt(dimIn.getText().toString().trim()));
                        } catch (Throwable ignored) {
                        }
                        try {
                            InstagramSettings.setConsciousLimitMinutes(Integer.parseInt(limIn.getText().toString().trim()));
                        } catch (Throwable ignored) {
                        }
                        InstagramRuntime.refreshLocalizedUi(false);
                        renderHub(activity, root, parentDlg, state);
                        toast(activity, InstagramI18n.t("Đã cập nhật hiển thị.", "Display settings updated."));
                    }
                })
                .setNeutralButton(InstagramI18n.t("Bật Khóa tập trung 24h", "Lock Focus 24h"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        InstagramSettings.activateFocusLockHours(24);
                        toast(activity, InstagramI18n.t("Đã kích hoạt Khóa tập trung 24 giờ.", "24-hour Focus Lock enabled."));
                    }
                })
                .setNegativeButton(InstagramI18n.t("Đóng", "Cancel"), null)
                .create());
    }

    private static void showVaultsModal(final Activity activity) {
        List<String> instants = InstagramMediaAndCreationHelpers.getInstantsVaultSnapshot();
        List<String> mentions = InstagramMediaAndCreationHelpers.getStoryMentionsSnapshot();

        StringBuilder sb = new StringBuilder();
        sb.append(InstagramAppearanceAndSystemHelpers.getOfflineUsageSummary()).append("\n\n");
        sb.append(InstagramI18n.t("• Kho ảnh nhanh đã lưu: ", "• Instants Vault: ")).append(instants.size()).append('\n');
        for (int i = 0; i < Math.min(8, instants.size()); i++) {
            sb.append("  - ").append(instants.get(i)).append('\n');
        }
        sb.append('\n').append(InstagramI18n.t("• Nhật ký thẻ nhắc Tin: ", "• Story Mentions Log: ")).append(mentions.size()).append('\n');
        for (int i = 0; i < Math.min(8, mentions.size()); i++) {
            sb.append("  - ").append(mentions.get(i)).append('\n');
        }
        sb.append('\n').append(InstagramI18n.t("• Theo dõi người hủy theo dõi:\n  ", "• Passive Follower Tracker:\n  "))
                .append(InstagramMediaAndCreationHelpers.getFollowerStatusSummary());
        List<String> unfollowers = InstagramMediaAndCreationHelpers.getLastUnfollowersSnapshot();
        for (int i = 0; i < Math.min(20, unfollowers.size()); i++) {
            sb.append("\n  - @").append(unfollowers.get(i));
        }

        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(InstagramI18n.t("Kho lưu trữ cục bộ", "Local Vaults & Insights"))
                .setMessage(sb.toString())
                .setNeutralButton(InstagramI18n.t("Lưu mốc & so sánh", "Commit & Compare"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        List<String> diff = InstagramMediaAndCreationHelpers.commitFollowerSnapshotAndDiff();
                        toast(activity, InstagramI18n.t(
                                "Đã cập nhật mốc. Số tài khoản không còn theo dõi: " + diff.size(),
                                "Baseline updated. Unfollowers detected: " + diff.size()
                        ));
                    }
                })
                .setNegativeButton(InstagramI18n.t("Xóa kho cục bộ", "Clear Local Vaults"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        InstagramMediaAndCreationHelpers.clearLocalVaults();
                        toast(activity, InstagramI18n.t("Đã xóa kho lưu trữ cục bộ.", "Local vaults cleared."));
                    }
                })
                .setPositiveButton(InstagramI18n.t("Đóng", "Close"), null)
                .create());
    }

    private static void showMobileConfigModal(final Activity activity) {
        LinearLayout box = makeModalBody(activity);
        final EditText jsonIn = addModalField(activity, box,
                InstagramI18n.t("Nhập JSON ghi đè {\"specifier\": value}", "Enter JSON overrides {\"specifier\": value}"),
                InstagramSettings.getMobileConfigOverridesJson(), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        jsonIn.setMinLines(4);

        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(InstagramI18n.t("Bộ ghi đè MobileConfig", "MobileConfig Overrides"))
                .setView(box)
                .setPositiveButton(InstagramI18n.t("Áp dụng", "Apply"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        if (InstagramSettings.setMobileConfigOverridesJson(jsonIn.getText().toString())) {
                            toast(activity, InstagramI18n.t("Đã nạp bảng ghi đè cục bộ.", "Local overrides reloaded."));
                        } else {
                            toast(activity, InstagramI18n.t("JSON ghi đè không hợp lệ.", "Invalid override JSON."));
                        }
                    }
                })
                .setNegativeButton(InstagramI18n.t("Đóng", "Cancel"), null)
                .create());
    }

    private static void showBackupRestoreModal(
            final Activity activity, final LinearLayout root, final AlertDialog parentDlg, final HubState state
    ) {
        LinearLayout box = makeModalBody(activity);
        final EditText payloadIn = addModalField(activity, box,
                InstagramI18n.t("Dán chuỗi JSON sao lưu để khôi phục", "Paste backup JSON payload to restore"),
                "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        payloadIn.setMinLines(5);

        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(InstagramI18n.t("Sao lưu & Khôi phục cấu hình", "Backup & Restore Settings"))
                .setView(box)
                .setPositiveButton(InstagramI18n.t("Sao chép bản xuất", "Copy Export JSON"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        copyToClipboard(activity, "Instagram X0R Backup", InstagramSettings.exportJson());
                        toast(activity, InstagramI18n.t("Đã sao chép JSON sao lưu.", "Backup JSON copied to clipboard."));
                    }
                })
                .setNeutralButton(InstagramI18n.t("Nhập JSON", "Import JSON"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        boolean ok = InstagramSettings.importJson(payloadIn.getText().toString());
                        if (ok) {
                            InstagramRuntime.refreshLocalizedUi(true);
                            renderHub(activity, root, parentDlg, state);
                            toast(activity, InstagramI18n.t("Khôi phục cấu hình thành công.", "Settings imported successfully."));
                        } else {
                            toast(activity, InstagramI18n.t("Tệp JSON không hợp lệ hoặc sai định dạng.", "Invalid or malformed JSON payload."));
                        }
                    }
                })
                .setNegativeButton(InstagramI18n.t("Đóng", "Close"), null)
                .create());
    }

    private static void showDiagnosticsModal(final Activity activity) {
        final String dump = InstagramWaveOSystemInnovationsHelpers.buildLocalHookHealthReport()
                + "\n" + InstagramLogger.dumpDiagnostics();
        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(InstagramI18n.t("Chẩn đoán Instagram X0R", "Instagram X0R Diagnostics"))
                .setMessage(dump)
                .setPositiveButton(InstagramI18n.t("Sao chép", "Copy"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        copyToClipboard(activity, "Instagram X0R Diagnostics", dump);
                        toast(activity, InstagramI18n.t("Đã sao chép nhật ký chẩn đoán.", "Diagnostics copied."));
                    }
                })
                .setNegativeButton(InstagramI18n.t("Đóng", "Close"), null)
                .create());
    }

    private static void showWaveOHubModal(final Activity activity) {
        final String report = InstagramWaveOSystemInnovationsHelpers.buildLocalHookHealthReport()
                + "\n" + InstagramWaveOSystemInnovationsHelpers.inspectStorageBreakdown(activity)
                + "\n" + InstagramI18n.t("— Két bài viết ngoại tuyến —\n", "--- Offline Bookmark Vault ---\n")
                + InstagramWaveOSystemInnovationsHelpers.getOfflineVaultSummary()
                + "\n" + InstagramI18n.t("— Nhật ký Tin đã thả tim —\n", "--- Own Story Like History ---\n")
                + InstagramWaveODmProfileHelpers.getOwnStoryLikeHistorySummary()
                + "\n" + InstagramI18n.t("— Yêu cầu theo dõi đã gửi —\n", "--- Sent Follow Requests ---\n")
                + InstagramWaveODmProfileHelpers.getSentFollowRequestsSummary()
                + "\n" + InstagramI18n.t("— Người xem Tin đã lưu —\n", "--- Archived Own Story Viewers ---\n")
                + InstagramWaveOPlaybackStoriesHelpers.getArchivedStoryViewersSummary()
                + "\n" + InstagramI18n.t("— Bộ sưu tập đã lưu (Markdown) —\n", "--- Saved Collections Export ---\n")
                + InstagramWaveTInnovationsHelpers.exportSavedCollectionsMarkdown();
        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(InstagramI18n.t("Trung tâm Instagram X0R", "Instagram X0R Hub"))
                .setMessage(report)
                .setPositiveButton(InstagramI18n.t("Sao chép", "Copy"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        copyToClipboard(activity, "Instagram X0R Hub", report);
                        toast(activity, InstagramI18n.t("Đã sao chép báo cáo X0R Hub.", "X0R Hub report copied."));
                    }
                })
                .setNegativeButton(InstagramI18n.t("Đóng", "Close"), null)
                .create());
    }

    private static void showPrivateDmVaultModal(final Activity activity) {
        if (InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked()) {
            toast(activity, InstagramI18n.t("Vui lòng mở khóa mã PIN X0R trước.", "Unlock your X0R App PIN first."));
            return;
        }
        String activeTid = InstagramWaveODmProfileHelpers.getActiveThreadKey();
        int playlistCount = activeTid != null ? InstagramWaveTSupersetHelpers.getChatMediaPlaylist(activeTid).size() : 0;
        int hiddenCount = InstagramWaveTSupersetHelpers.getHiddenThreadIds().size();
        String msg = InstagramI18n.t("— Tin nhắn thu hồi cục bộ —\n", "--- Archived Unsent DMs ---\n")
                + InstagramWaveTSupersetHelpers.getSavedDeletedMessagesSummary()
                + "\n\n" + InstagramI18n.t("• Đoạn chat trong két ẩn: ", "• Hidden Vault Threads: ") + hiddenCount
                + "\n" + InstagramI18n.t("• Ảnh/bài vĩnh viễn trong luồng lướt chat: ", "• Chat Media Walk items (active thread): ") + playlistCount;
        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(InstagramI18n.t("Két DM riêng tư X0R", "Private X0R DM Vault"))
                .setMessage(msg)
                .setPositiveButton(InstagramI18n.t("Xóa sạch tin thu hồi", "Clear Unsent DMs"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        InstagramWaveTSupersetHelpers.clearSavedDeletedMessages();
                        InstagramWaveTSupersetHelpers.clearChatMediaPlaylists();
                        toast(activity, InstagramI18n.t("Đã xóa sạch két DM cục bộ.", "Cleared local DM archive & media playlist."));
                    }
                })
                .setNegativeButton(InstagramI18n.t("Đóng", "Close"), null)
                .create());
    }

    private static void showQuickProfilesAndWaveTModal(
            final Activity activity, final LinearLayout root, final AlertDialog parentDlg, final HubState state
    ) {
        LinearLayout box = makeModalBody(activity);
        final String[] profileIds = new String[]{"balanced_x0r", "minimalist", "ghost_max", "creator_hd"};
        final String[] profileLabels = new String[]{
                InstagramI18n.t("Cân bằng X0R (Balanced)", "Balanced X0R"),
                InstagramI18n.t("Tối giản tập trung (Minimalist)", "Minimalist Focus"),
                InstagramI18n.t("Ẩn danh tối đa (Stealth Ghost Max)", "Stealth Ghost Max"),
                InstagramI18n.t("Sáng tạo HD (Creator HD Studio)", "Creator HD Studio")
        };
        final EditText budgetIn = addModalField(activity, box,
                InstagramI18n.t("Hạn mức Reels mỗi ngày (5–240 phút)", "Daily Reels Time Budget (5–240 min)"),
                String.valueOf(InstagramWaveTInnovationsHelpers.getDailyReelsBudgetMinutes()),
                InputType.TYPE_CLASS_NUMBER);
        final EditText mutedKwIn = addModalField(activity, box,
                InstagramI18n.t("Từ khóa ẩn bình luận/chú thích (phân cách bằng dấu phẩy)", "Muted comment/caption keywords (comma-separated)"),
                InstagramWaveTInnovationsHelpers.getMutedKeywordsCsv(),
                InputType.TYPE_CLASS_TEXT);
        final EditText storyStyleIn = addModalField(activity, box,
                InstagramI18n.t("Định dạng giờ Tin (24h | 12h | iso | dual)", "Story timestamp format (24h | 12h | iso | dual)"),
                InstagramWaveTSupersetHelpers.getCustomStoryTimestampStyle(),
                InputType.TYPE_CLASS_TEXT);
        final EditText likeAnimIn = addModalField(activity, box,
                InstagramI18n.t("Hiệu ứng thả tim (classic | minimal_pulse | accent_glow | instant_none)", "Like animation preset (classic | minimal_pulse | accent_glow | instant_none)"),
                InstagramWaveTSupersetHelpers.resolveCustomLikeAnimationMode(),
                InputType.TYPE_CLASS_TEXT);
        final EditText hiddenTidIn = addModalField(activity, box,
                InstagramI18n.t("Bật/tắt ID đoạn chat trong két ẩn (tùy chọn)", "Toggle Hidden Chat Vault thread ID (optional)"),
                "",
                InputType.TYPE_CLASS_TEXT);

        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(InstagramI18n.t("Hồ sơ nhanh X0R: ", "X0R Quick Profiles: ") + InstagramWaveTInnovationsHelpers.getActiveX0rProfile())
                .setView(box)
                .setPositiveButton(InstagramI18n.t("Lưu thiết lập", "Save Controls"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        try {
                            int mins = Integer.parseInt(budgetIn.getText().toString().trim());
                            InstagramWaveTInnovationsHelpers.setDailyReelsBudgetMinutes(mins);
                        } catch (Throwable ignored) {
                        }
                        InstagramWaveTInnovationsHelpers.setMutedKeywordsCsv(mutedKwIn.getText().toString());
                        InstagramWaveTSupersetHelpers.setCustomStoryTimestampStyle(storyStyleIn.getText().toString());
                        InstagramWaveTSupersetHelpers.setCustomLikeAnimationMode(likeAnimIn.getText().toString());
                        String tid = hiddenTidIn.getText().toString().trim();
                        if (!tid.isEmpty()) {
                            InstagramWaveTSupersetHelpers.toggleHiddenChatThread(tid);
                        }
                        renderHub(activity, root, parentDlg, state);
                        toast(activity, InstagramI18n.t("Đã lưu cấu hình Wave T.", "Wave T controls saved."));
                    }
                })
                .setNeutralButton(InstagramI18n.t("Chọn Hồ sơ / Hoàn tác", "Switch Profile / Rollback"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        CharSequence[] choices = new CharSequence[]{
                                profileLabels[0], profileLabels[1], profileLabels[2], profileLabels[3],
                                InstagramI18n.t("↩ Hoàn tác về bản chụp trước", "↩ Rollback to Snapshot")
                        };
                        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                                .setTitle(InstagramI18n.t("Chuyển Hồ sơ nhanh X0R", "Switch X0R Quick Profile"))
                                .setItems(choices, (di, which) -> {
                                    boolean ok = (which >= 0 && which < profileIds.length)
                                            ? InstagramWaveTInnovationsHelpers.applyNamedX0rProfile(profileIds[which])
                                            : InstagramWaveTInnovationsHelpers.rollbackNamedX0rProfile();
                                    renderHub(activity, root, parentDlg, state);
                                    toast(activity, ok
                                            ? InstagramI18n.t("Đã áp dụng hồ sơ: ", "Applied profile: ") + InstagramWaveTInnovationsHelpers.getActiveX0rProfile()
                                            : InstagramI18n.t("Không thể đổi hồ sơ (đang khóa Tập trung hoặc khóa PIN).", "Profile change blocked (Focus Lock or App PIN active)."));
                                })
                                .create());
                    }
                })
                .setNegativeButton(InstagramI18n.t("Đóng", "Close"), null)
                .create());
    }

    private static void showLicensesModal(final Activity activity) {
        String text = InstagramI18n.t(
                "Instagram X0R (KazeXor Patches)\n"
                        + "Bản quyền (C) 2025-2026 KazeXor Contributors.\n"
                        + "Phân phối theo giấy phép GNU GPL v3.0 — KHÔNG CÓ BẢO HÀNH (NO WARRANTY).\n"
                        + "Mã nguồn tương ứng & giấy phép đầy đủ:\n"
                        + "https://github.com/K4Z3X0R/kazexor-patches\n\n"
                        + "Ghi công hệ sinh thái nguồn mở tương thích Morphe (GPL-3.0 §7b/c):\n"
                        + "• Morphe Patcher Framework (GPL-3.0) — morphe.software\n"
                        + "• HushGram / HushGram Patches (GPL-3.0) — nghiên cứu kiến trúc tải & ẩn danh\n"
                        + "• Crimera Piko & Piko-IG-Lite (GPL-3.0) — nghiên cứu bộ lọc mạng & gỡ quảng cáo\n"
                        + "• Oxbow / Feurstagram, Southstar21, Brosssh, AhmedYarub, Brandonp2412, Proteus, D-moniakPatches, Wagg13Patch, Dudek, Kveld9, Warleysr, Zerobun0, Giaaaacomo, Dan1el, AAK1767 SaveInstants (GPL-3.0)\n"
                        + "• Instafel (MIT, mamiiblt) — nghiên cứu tài liệu tham số cấu hình\n\n"
                        + "100% tương thích thiết bị không root, không tích hợp phần mềm mã nguồn đóng.",
                "Instagram X0R (KazeXor Patches)\n"
                        + "Copyright (C) 2025-2026 KazeXor Contributors.\n"
                        + "Licensed under GNU GPL v3.0 — comes with ABSOLUTELY NO WARRANTY.\n"
                        + "Corresponding Source & full license text:\n"
                        + "https://github.com/K4Z3X0R/kazexor-patches\n\n"
                        + "Open-Source Ecosystem & Morphe-Compatible Attributions (GPL-3.0 §7b/c):\n"
                        + "• Morphe Patcher Framework (GPL-3.0) — morphe.software\n"
                        + "• HushGram (GPL-3.0) — structural media download & ghost architecture research\n"
                        + "• Crimera Piko & Piko-IG-Lite (GPL-3.0) — feed & network filter research\n"
                        + "• Oxbow / Feurstagram, Southstar21, Brosssh, AhmedYarub, Brandonp2412, Proteus, D-moniakPatches, Wagg13Patch, Dudek, Kveld9, Warleysr, Zerobun0, Giaaaacomo, Dan1el, AAK1767 SaveInstants (GPL-3.0)\n"
                        + "• Instafel (MIT, mamiiblt) — configuration parameter research\n\n"
                        + "100% non-root compatible with zero closed-source mod code."
        );
        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(InstagramI18n.t("Giấy phép & Ghi công nguồn mở", "Licenses & Open-Source Notices"))
                .setMessage(text)
                .setPositiveButton(InstagramI18n.t("Đóng", "Close"), null)
                .create());
    }

    private static void showResetConfirmModal(
            final Activity activity, final LinearLayout root, final AlertDialog parentDlg, final HubState state
    ) {
        showChildDialog(activity, new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(InstagramI18n.t("Khôi phục mặc định?", "Reset to defaults?"))
                .setMessage(InstagramI18n.t(
                        "Tất cả các công tắc tùy chọn sẽ trở về mặc định. Mã PIN khóa ứng dụng được giữ nguyên.",
                        "All optional switches will return to defaults. Your App Lock PIN is preserved."
                ))
                .setPositiveButton(InstagramI18n.t("Đặt lại", "Reset"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        if (InstagramSettings.resetAllToDefaults()) {
                            InstagramRuntime.refreshLocalizedUi(true);
                            renderHub(activity, root, parentDlg, state);
                            toast(activity, InstagramI18n.t("Đã khôi phục mặc định.", "Defaults restored."));
                        } else {
                            toast(activity, InstagramI18n.t("Khóa tập trung đang bật, không thể đặt lại.", "Focus Lock active; reset blocked."));
                        }
                    }
                })
                .setNegativeButton(InstagramI18n.t("Hủy", "Cancel"), null)
                .create());
    }

    private static void showChildDialog(final Activity activity, final AlertDialog dlg) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || dlg == null) {
            return;
        }
        dismissSafe(ACTIVE_CHILD_DIALOGS.remove(activity));
        dlg.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface d) {
                if (ACTIVE_CHILD_DIALOGS.get(activity) == dlg) {
                    ACTIVE_CHILD_DIALOGS.remove(activity);
                }
            }
        });
        ACTIVE_CHILD_DIALOGS.put(activity, dlg);
        try {
            if (dlg.getWindow() != null) {
                InstagramRuntime.applySecureFlagPolicy(dlg.getWindow());
            }
            dlg.show();
        } catch (Throwable t) {
            ACTIVE_CHILD_DIALOGS.remove(activity);
            InstagramLogger.error("Child dialog show failed", t);
        }
    }

    // ── UI Building Blocks ─────────────────────────────────────────────────────

    private static void addFilterChip(
            final Activity activity,
            AuroraTokens.AuroraPalette p,
            float dp,
            LinearLayout parent,
            final String key,
            String label,
            int activeColor,
            final HubState state,
            final java.util.List<TextView> chipList,
            final java.util.List<String> keyList,
            final java.util.List<Integer> colorList,
            final Runnable onSelect
    ) {
        boolean selected = key.equals(state.selectedFilter);
        TextView chip = AuroraComponents.makeChip(activity, p, label, selected, activeColor, v -> {
            state.selectedFilter = key;
            if (onSelect != null) onSelect.run();
        });
        chipList.add(chip);
        keyList.add(key);
        colorList.add(activeColor);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(dp, 6));
        chip.setLayoutParams(lp);
        parent.addView(chip);
    }

    private static volatile String lastPresetUndoJson;

    private static void addPresetBtn(
            final Activity activity,
            AuroraTokens.AuroraPalette p,
            float dp,
            LinearLayout parent,
            final String id,
            String label,
            int color,
            final LinearLayout root,
            final AlertDialog dialog,
            final HubState state
    ) {
        TextView btn = AuroraComponents.makeChip(activity, p, label, false, color, v -> {
            lastPresetUndoJson = InstagramSettings.exportJson();
            InstagramSettings.applyPreset(id);
            InstagramRuntime.refreshLocalizedUi(false);
            renderHub(activity, root, dialog, state);
            toast(activity, InstagramI18n.t("Đã áp dụng bộ cấu hình nhanh.", "Preset applied."));
        });
        btn.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMarginEnd(dp(dp, 6));
        btn.setLayoutParams(lp);
        parent.addView(btn);
    }

    private interface AuroraSwitchHandler {
        void onToggle(AuroraComponents.AuroraSwitch sw, boolean checked);
    }

    private static void addDirectSwitchRow(
            Activity activity,
            AuroraTokens.AuroraPalette p,
            float dp,
            LinearLayout parent,
            String title,
            String desc,
            boolean checked,
            AuroraSwitchHandler listener
    ) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(dp, 6), 0, dp(dp, 6));

        LinearLayout col = new LinearLayout(activity);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView t = new TextView(activity);
        t.setText(title);
        t.setTextColor(p.textPrimary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        col.addView(t);

        TextView d = new TextView(activity);
        d.setText(desc);
        d.setTextColor(p.textSecondary);
        d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        col.addView(d);
        row.addView(col);

        final AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(activity, p, checked);
        sw.setContentDescription(title);
        sw.setOnCheckedChangeListener((swView, isChecked) -> {
            if (listener != null) listener.onToggle(sw, isChecked);
        });
        row.setOnClickListener(v -> sw.toggle());
        row.addView(sw);
        parent.addView(row);
    }

    private static void addToolAction(
            Activity activity,
            AuroraTokens.AuroraPalette p,
            float dp,
            LinearLayout parent,
            String title,
            String sub,
            final Runnable onClick
    ) {
        View div = new View(activity);
        div.setBackgroundColor(p.divider);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        dlp.topMargin = dp(dp, 8);
        parent.addView(div, dlp);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, dp(dp, 10), 0, dp(dp, 4));
        AuroraMotion.attachSpringPress(row, p);
        row.setOnClickListener(v -> onClick.run());

        TextView t = new TextView(activity);
        t.setText(title);
        t.setTextColor(p.textPrimary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(t);

        TextView s = new TextView(activity);
        s.setText(sub);
        s.setTextColor(p.textSecondary);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        row.addView(s);
        parent.addView(row);
    }

    private static LinearLayout makeModalBody(Activity activity) {
        float dp = activity.getResources().getDisplayMetrics().density;
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(dp, 18), dp(dp, 12), dp(dp, 18), dp(dp, 8));
        return box;
    }

    private static EditText addModalField(Activity activity, LinearLayout box, String label, String initial, int inputType) {
        float dp = activity.getResources().getDisplayMetrics().density;
        TextView lbl = new TextView(activity);
        lbl.setText(label);
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        lbl.setPadding(0, dp(dp, 6), 0, dp(dp, 2));
        box.addView(lbl);

        EditText et = new EditText(activity);
        et.setInputType(inputType);
        et.setText(initial != null ? initial : "");
        box.addView(et);
        return et;
    }

    private static TextView makePillButton(Activity activity, float dp, String text, int bgColor, int textColor) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextColor(textColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(dp, 11), dp(dp, 6), dp(dp, 11), dp(dp, 6));
        tv.setBackground(makeGlassCard(dp, bgColor, 12));
        return tv;
    }

    private static GradientDrawable makeGlassCard(float dp, int fillColor, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(fillColor);
        gd.setCornerRadius(dp(dp, radiusDp));
        gd.setStroke(Math.max(1, (int) dp), BORDER_GLASS);
        return gd;
    }

    private static void updateHeaderCounter(TextView subtitle) {
        int active = InstagramSettings.getActiveCount();
        int total = InstagramPatchFeature.values().length;
        String paused = InstagramSettings.isMasterPaused()
                ? InstagramI18n.t(" • ĐANG TẠM DỪNG", " • PAUSED")
                : "";
        subtitle.setText(InstagramI18n.t(
                active + "/" + total + " tính năng đang bật" + paused,
                active + "/" + total + " features active" + paused
        ));
    }

    private static String langLabel() {
        return app.zaxor.aurora.AuroraI18n.chipLabel(InstagramSettings.getLanguage());
    }

    private static void copyToClipboard(Context ctx, String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                ClipData clip = ClipData.newPlainText(label, text);
                if (android.os.Build.VERSION.SDK_INT >= 24) {
                    android.os.PersistableBundle extras = new android.os.PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                }
                cm.setPrimaryClip(clip);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void toast(Context ctx, String msg) {
        try {
            Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
        }
    }

    private static int dp(float density, int v) {
        return Math.round(v * density);
    }
}
