// extensions/discord/src/main/java/app/zaxor/extension/discord/DiscordSettingsDialog.java
// Java / Android API 26+ / Bilingual (VI/EN) Aurora X0R v2 Blurple Prism Control Hub for Discord X0R

package app.zaxor.extension.discord;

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
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

@SuppressWarnings("unused")
public final class DiscordSettingsDialog extends Dialog {

    private static final int ACCENT_BLURPLE = Color.parseColor("#5865F2");
    private static final int ACCENT_VIOLET = Color.parseColor("#7C3AED");
    private static final int ACCENT_CYAN = Color.parseColor("#06B6D4");

    private static final int FILTER_ALL = 0;
    private static final int FILTER_ENABLED = 1;
    private static final int FILTER_FAVORITES = 2;
    private static final int FILTER_RECENTS = 3;

    private final Activity host;
    private AuroraConfig auroraConfig;
    private AuroraTokens.AuroraPalette aurora;
    private LinearLayout rootContainer;
    private LinearLayout heroHolder;
    private LinearLayout featuresHost;
    private String searchQuery = "";
    private int activeFilter = FILTER_ALL;

    public DiscordSettingsDialog(Activity host) {
        super(host, android.R.style.Theme_Material_NoActionBar);
        this.host = host;
    }

    private AuroraTokens.BrandSpec discordBrandSpec() {
        return new AuroraTokens.BrandSpec(
                "Discord X0R",
                "Zero-Telemetry Chat, Voice & Privacy Suite",
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(host),
                ACCENT_BLURPLE,
                ACCENT_VIOLET,
                ACCENT_CYAN,
                "https://github.com/K4Z3X0R/kazexor-patches",
                new String[]{
                        "Aurora X0R v2 UI Engine (14 Themes, 0.25x AGSL, Bento Ring Gauge & 120Hz)",
                        (DiscordPatchFeature.values().length + 1) + " non-root patches for Discord 356.11 - Stable with dynamic HBC98 Prelude + Native Privacy Shield",
                        "Honest Policy Boundary: zero paid Nitro paywall bypasses or account-risk ToS exploits",
                        "GPL-3.0 credits: fyfixCOM/fifix, Bettercord, jrddupont, Axandel, JAPofc & MorpheApp"
                }
        );
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, discordBrandSpec());
        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(aurora.bgTop));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
            DiscordAppLock.secureDialog(this);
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
        aurora = AuroraTokens.resolve(host, auroraConfig, discordBrandSpec());
        AuroraComponents.registerSecureHost(host, DiscordAppLock.isRecentsShieldRequired());
        Window w = getWindow();
        if (w != null) {
            AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
            DiscordAppLock.secureDialog(this);
        }
        if (AuroraConfig.hasLanguageModeStored(host)) {
            String globalLang = AuroraConfig.getLanguageMode(host);
            if (!globalLang.equals(DiscordSettings.getLanguage())) {
                DiscordSettings.setLanguage(globalLang);
            }
        }
        app.zaxor.aurora.AuroraI18n.applyLayoutDirection(rootContainer,
                app.zaxor.aurora.AuroraI18n.resolveForAurora(host, DiscordI18n.isVietnamese()));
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

        if (DiscordLogger.isSafeModeActive()) {
            body.addView(buildSafeModeBanner());
        }

        body.addView(buildLanguageAndPauseRow());
        body.addView(buildToolsGrid());
        body.addView(buildSearchAndFilters());

        featuresHost = new LinearLayout(host);
        featuresHost.setOrientation(LinearLayout.VERTICAL);
        body.addView(featuresHost, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        rebuildFeatureList();

        body.addView(buildFooter());
        rootContainer.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        DiscordWindowController.applyNightDimmerToDialog(host, this);
    }

    private void rebuildHeroDashboard() {
        if (heroHolder == null) return;
        heroHolder.removeAllViews();
        int active = DiscordSettings.getEnabledAppliedCount();
        int applied = DiscordSettings.getAppliedCount();
        View hero = AuroraHubChrome.buildHeroDashboard(
                host, discordBrandSpec(), auroraConfig, aurora,
                active, applied, DiscordI18n.isVietnamese(), this::rebuildUi, this::dismiss);
        heroHolder.addView(hero, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private View buildSafeModeBanner() {
        LinearLayout card = makeCard();
        TextView msg = new TextView(host);
        msg.setText(DiscordI18n.t(
                "Chế độ An toàn CrashGuard đang bật sau nhiều lần văng app. Các hook thường đang tạm dừng.",
                "CrashGuard Safe Mode is active after repeated crashes. Non-security hooks are paused."));
        msg.setTextColor(aurora.textPrimary);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        card.addView(msg);

        TextView clearBtn = AuroraComponents.makeButton(host, aurora,
                DiscordI18n.t("Thoát Chế độ An toàn", "Exit Safe Mode"), 2, v -> {
                    DiscordLogger.clearSafeMode();
                    rebuildUi();
                    DiscordRuntime.refreshActiveWindow();
                });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(8);
        card.addView(clearBtn, blp);
        return card;
    }

    private View buildLanguageAndPauseRow() {
        LinearLayout card = makeCard();
        card.setOrientation(LinearLayout.VERTICAL);

        LinearLayout pauseRow = new LinearLayout(host);
        pauseRow.setOrientation(LinearLayout.HORIZONTAL);
        pauseRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout txt = new LinearLayout(host);
        txt.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(host);
        title.setText(DiscordI18n.t("Tạm dừng toàn bộ (Trừ khóa bảo mật)", "Master Pause (Security stays ON)"));
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        txt.addView(title);
        TextView sub = new TextView(host);
        sub.setText(DiscordI18n.t("Tạm trả Discord về nguyên bản mà không mất cấu hình.",
                "Temporarily bypass non-security hooks while keeping toggles."));
        sub.setTextColor(aurora.textSecondary);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        txt.addView(sub);
        pauseRow.addView(txt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(
                host, aurora, DiscordSettings.isMasterPaused());
        sw.setOnCheckedChangeListener((btn, checked) -> {
            if (DiscordAppLock.isLockEnabled()) {
                sw.setCheckedImmediate(!checked);
                DiscordAppLock.confirmSensitiveChange(host, () -> {
                    sw.setCheckedImmediate(checked);
                    DiscordSettings.setMasterPaused(checked);
                    rebuildUi();
                    DiscordRuntime.refreshActiveWindow();
                }, null);
                return;
            }
            DiscordSettings.setMasterPaused(checked);
            rebuildHeroDashboard();
            DiscordRuntime.refreshActiveWindow();
        });
        pauseRow.addView(sw);
        card.addView(pauseRow);

        LinearLayout langRow = new LinearLayout(host);
        langRow.setOrientation(LinearLayout.HORIZONTAL);
        langRow.setGravity(Gravity.CENTER_VERTICAL);
        langRow.setPadding(0, dp(10), 0, 0);
        TextView lTitle = new TextView(host);
        lTitle.setText(DiscordI18n.t("Ngôn ngữ giao diện", "Interface Language"));
        lTitle.setTextColor(aurora.textSecondary);
        lTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        langRow.addView(lTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        String curLang = DiscordSettings.getLanguage();
        TextView langBtn = AuroraComponents.makeButton(host, aurora,
                app.zaxor.aurora.AuroraI18n.displayLabel(curLang), 1, v ->
                        app.zaxor.aurora.AuroraLanguagePickerDialog.show(host, discordBrandSpec(), curLang, chosen -> {
                            DiscordSettings.setLanguage(chosen);
                            rebuildUi();
                        }));
        langRow.addView(langBtn);
        card.addView(langRow);
        return card;
    }

    private View buildToolsGrid() {
        LinearLayout wrap = new LinearLayout(host);
        wrap.setOrientation(LinearLayout.VERTICAL);
        TextView hdr = new TextView(host);
        hdr.setText(DiscordI18n.t("CÔNG CỤ & TIỆN ÍCH NHANH", "STUDIOS & QUICK TOOLS"));
        hdr.setTextColor(aurora.accent);
        hdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        hdr.setTypeface(Typeface.DEFAULT_BOLD);
        hdr.setPadding(dp(4), dp(4), 0, dp(6));
        wrap.addView(hdr);

        String[][] rows = {
                {"profiles", DiscordI18n.t("Hồ sơ nhanh", "Quick Profiles"), DiscordI18n.t("1 chạm + Hoàn tác", "1-tap + Undo"),
                        "display", DiscordI18n.t("Dịu mắt & Hoạt ảnh", "Dimmer & Speed"), DiscordSettings.getDimmerIntensityPct() + "% · " + DiscordSettings.getAnimSpeedPct() + "%"},
                {"applock", DiscordI18n.t("Khóa & Mã PIN", "App Lock & PIN"), DiscordI18n.t("Vân tay / PBKDF2", "Biometric / PBKDF2"),
                        "keywords", DiscordI18n.t("Lọc từ khóa", "Keyword Filter"), DiscordI18n.t("Che spoiler cục bộ", "Client-side spoiler")},
                {"cache", DiscordI18n.t("Dọn bộ nhớ đệm", "Safe Cache Cleaner"), DiscordI18n.t("An toàn NIO", "Symlink-safe NIO"),
                        "diag", DiscordI18n.t("Chẩn đoán", "Diagnostics"), DiscordI18n.t("Hook Native + JS", "Native + JS hits")},
                {"backup", DiscordI18n.t("Sao lưu JSON", "JSON Backup"), DiscordI18n.t("Xuất / Nhập SAF", "SAF Export / Import"),
                        "reset", DiscordI18n.t("Đặt lại mặc định", "Reset Defaults"), DiscordI18n.t("Giữ khóa bảo mật", "Keeps AppLock")}
        };

        for (String[] r : rows) {
            LinearLayout row = new LinearLayout(host);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = dp(8);
            row.addView(makeToolTile(r[0], r[1], r[2]), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(new View(host), new LinearLayout.LayoutParams(dp(8), 1));
            row.addView(makeToolTile(r[3], r[4], r[5]), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            wrap.addView(row, rlp);
        }
        return wrap;
    }

    private View makeToolTile(String id, String title, String sub) {
        LinearLayout tile = new LinearLayout(host);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(dp(12), dp(10), dp(12), dp(10));
        tile.setBackground(AuroraGraphics.makeGlassCard(host, aurora, true, false, 0));
        TextView t = new TextView(host);
        t.setText(title);
        t.setTextColor(aurora.textPrimary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        tile.addView(t);
        TextView s = new TextView(host);
        s.setText(sub);
        s.setTextColor(aurora.textSecondary);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        tile.addView(s);
        tile.setOnClickListener(v -> openTool(id));
        return tile;
    }

    private View buildSearchAndFilters() {
        LinearLayout col = new LinearLayout(host);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(0, dp(8), 0, dp(8));

        EditText search = new EditText(host);
        int featCount = DiscordPatchFeature.values().length;
        search.setHint(DiscordI18n.t("Tìm trong " + featCount + " tính năng Discord X0R...", "Search " + featCount + " Discord X0R features..."));
        search.setText(searchQuery);
        search.setTextColor(aurora.textPrimary);
        search.setHintTextColor(aurora.textSecondary);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        search.setPadding(dp(14), dp(10), dp(14), dp(10));
        search.setBackground(AuroraGraphics.makeGlassCard(host, aurora, false, false, 0));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                searchQuery = s != null ? s.toString().trim().toLowerCase(Locale.ROOT) : "";
                rebuildFeatureList();
            }
        });
        col.addView(search);

        LinearLayout chips = new LinearLayout(host);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setPadding(0, dp(8), 0, 0);
        String[] labels = {
                DiscordI18n.t("Tất cả", "All"),
                DiscordI18n.t("Đang bật", "Active"),
                DiscordI18n.t("Yêu thích", "Favorites"),
                DiscordI18n.t("Gần đây", "Recents")
        };
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            TextView chip = AuroraComponents.makeButton(host, aurora, labels[i],
                    activeFilter == idx ? 0 : 1, v -> {
                        activeFilter = idx;
                        rebuildUi();
                    });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.setMarginStart(dp(6));
            chips.addView(chip, lp);
        }
        col.addView(chips);
        return col;
    }

    private void rebuildFeatureList() {
        if (featuresHost == null) return;
        featuresHost.removeAllViews();
        boolean vi = DiscordI18n.isVietnamese();
        Set<String> favs = AuroraConfig.getFavorites(host);
        List<String> recents = AuroraConfig.getRecents(host);

        for (DiscordPatchFeature.Section sec : DiscordPatchFeature.Section.values()) {
            LinearLayout secWrap = new LinearLayout(host);
            secWrap.setOrientation(LinearLayout.VERTICAL);
            int added = 0;

            for (DiscordPatchFeature f : DiscordPatchFeature.values()) {
                if (f.section != sec) continue;
                boolean applied = DiscordSettings.isApplied(f);
                boolean enabled = DiscordSettings.isFeatureToggledOn(f);
                if (activeFilter == FILTER_ENABLED && !(applied && enabled)) continue;
                if (activeFilter == FILTER_FAVORITES && !favs.contains(f.id)) continue;
                if (activeFilter == FILTER_RECENTS && !recents.contains(f.id)) continue;
                if (!searchQuery.isEmpty()) {
                    String foldedQ = app.zaxor.aurora.AuroraI18n.foldForSearch(searchQuery);
                    String trT = app.zaxor.aurora.AuroraI18n.translateEnToTr(f.titleEn);
                    String trD = app.zaxor.aurora.AuroraI18n.translateEnToTr(f.descEn);
                    String hay = app.zaxor.aurora.AuroraI18n.foldForSearch(
                            f.titleVi + " " + f.titleEn + " " + trT + " " + f.descVi + " " + f.descEn + " " + trD + " " + f.id);
                    if (!hay.contains(foldedQ)) continue;
                }
                secWrap.addView(buildFeatureCard(f, vi, applied, enabled));
                added++;
            }

            if (added > 0) {
                TextView sh = new TextView(host);
                Locale displayLoc = DiscordI18n.isTurkish() ? Locale.forLanguageTag("tr") : Locale.ROOT;
                sh.setText(DiscordI18n.t(sec.titleVi, sec.titleEn).toUpperCase(displayLoc) + " (" + added + ")");
                sh.setTextColor(aurora.accent);
                sh.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                sh.setTypeface(Typeface.DEFAULT_BOLD);
                sh.setPadding(dp(4), dp(12), 0, dp(6));
                featuresHost.addView(sh);
                featuresHost.addView(secWrap);
            }
        }
    }

    private View buildFeatureCard(DiscordPatchFeature f, boolean vi, boolean applied, boolean enabled) {
        LinearLayout card = makeCard();
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        String featTitle = DiscordI18n.t(f.titleVi, f.titleEn);
        String featDesc = DiscordI18n.t(f.descVi, f.descEn);
        AuroraComponents.attachCopyFeatureNameOnLongPress(card, featTitle, aurora, DiscordSettings.getLanguage());

        View star = AuroraHubChrome.makeFavoriteStarButton(host, aurora, f.id, () -> {
            if (activeFilter == FILTER_FAVORITES) rebuildFeatureList();
        });
        LinearLayout.LayoutParams starLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        starLp.setMarginEnd(dp(6));
        card.addView(star, starLp);

        LinearLayout txt = new LinearLayout(host);
        txt.setOrientation(LinearLayout.VERTICAL);
        txt.setPadding(dp(4), 0, dp(10), 0);
        TextView t = new TextView(host);
        t.setText(featTitle);
        t.setTextColor(applied ? aurora.textPrimary : aurora.textSecondary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        txt.addView(t);

        TextView d = new TextView(host);
        d.setText(applied ? featDesc
                : DiscordI18n.t("Chưa chọn khi vá APK", "Not selected when patching APK"));
        d.setTextColor(aurora.textSecondary);
        d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        txt.addView(d);
        card.addView(txt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (!applied) {
            TextView off = new TextView(host);
            off.setText("OFF");
            off.setTextColor(aurora.textSecondary);
            off.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            off.setPadding(dp(8), dp(4), dp(8), dp(4));
            card.addView(off);
            return card;
        }

        final boolean isSec = f == DiscordPatchFeature.BIOMETRIC_APP_LOCK
                || f == DiscordPatchFeature.PRIVACY_RECENTS_SHIELD;
        final AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, enabled);
        sw.setContentDescription(featTitle);
        sw.setOnCheckedChangeListener((btn, checked) -> {
            if (f == DiscordPatchFeature.BIOMETRIC_APP_LOCK && checked && !DiscordAppLock.isDeviceAuthAvailable(host)) {
                sw.setCheckedImmediate(false);
                Toast.makeText(host,
                        DiscordI18n.t("Hãy đặt mã PIN hoặc khóa máy trước", "Set a custom PIN or device lock first"),
                        Toast.LENGTH_LONG).show();
                openTool("applock");
                return;
            }
            if (isSec && DiscordAppLock.isLockEnabled()) {
                sw.setCheckedImmediate(!checked);
                DiscordAppLock.confirmSensitiveChange(host, () -> {
                    sw.setCheckedImmediate(checked);
                    DiscordSettings.setFeatureToggledOn(f, checked);
                    if (f == DiscordPatchFeature.BIOMETRIC_APP_LOCK && checked) DiscordAppLock.markSessionUnlocked();
                    AuroraConfig.recordRecent(host, f.id);
                    rebuildUi();
                    DiscordRuntime.refreshActiveWindow();
                }, null);
                return;
            }
            DiscordSettings.setFeatureToggledOn(f, checked);
            if (f == DiscordPatchFeature.BIOMETRIC_APP_LOCK && checked) DiscordAppLock.markSessionUnlocked();
            if (isSec) {
                AuroraComponents.registerSecureHost(host, DiscordAppLock.isRecentsShieldRequired());
                DiscordAppLock.secureDialog(this);
            }
            AuroraConfig.recordRecent(host, f.id);
            rebuildHeroDashboard();
            DiscordRuntime.refreshActiveWindow();
        });
        card.setOnClickListener(v -> sw.toggle());
        card.addView(sw);
        return card;
    }

    private void openTool(String id) {
        if ("profiles".equals(id)) {
            String[] items = {
                    DiscordI18n.t("Bảo mật tối đa (Privacy Max)", "Privacy Max"),
                    DiscordI18n.t("Gọn sạch AMOLED (Clean AMOLED)", "Clean AMOLED"),
                    DiscordI18n.t("Chat & Thoại nâng cao (Power Chat)", "Power Chat"),
                    DiscordI18n.t("Mặc định cân bằng", "Balanced Defaults")
            };
            String[] ids = {"privacy_max", "clean_amoled", "power_chat", "default"};
            AlertDialog.Builder b = new AlertDialog.Builder(host)
                    .setTitle(DiscordI18n.t("Hồ sơ nhanh", "Quick Profiles"))
                    .setItems(items, (d, which) -> {
                        DiscordSettings.applyQuickProfile(ids[which]);
                        rebuildUi();
                        DiscordRuntime.refreshActiveWindow();
                    })
                    .setNegativeButton(DiscordI18n.t("Đóng", "Close"), null);
            if (DiscordSettings.canUndoQuickProfile()) {
                b.setNeutralButton(DiscordI18n.t("Hoàn tác", "Undo"), (d, w) -> {
                    DiscordSettings.undoQuickProfile();
                    rebuildUi();
                    DiscordRuntime.refreshActiveWindow();
                });
            }
            AlertDialog dlg = b.create();
            DiscordAppLock.secureDialog(dlg);
            DiscordAppLock.trackOwnedDialog(dlg);
            dlg.show();
        } else if ("display".equals(id)) {
            showDisplayStudio();
        } else if ("applock".equals(id)) {
            showAppLockStudio();
        } else if ("keywords".equals(id)) {
            EditText input = new EditText(host);
            input.setText(DiscordSettings.getKeywordFilters());
            input.setHint(DiscordI18n.t("vd: spoiler, leak, crypto", "e.g. spoiler, leak, scam"));
            AlertDialog dlg = new AlertDialog.Builder(host)
                    .setTitle(DiscordI18n.t("Bộ lọc từ khóa spoiler cục bộ", "Local Spoiler Word Filter"))
                    .setView(input)
                    .setPositiveButton(DiscordI18n.t("Lưu", "Save"), (d, w) -> {
                        DiscordSettings.setKeywordFilters(input.getText() != null ? input.getText().toString() : "");
                        Toast.makeText(host, DiscordI18n.t("Đã lưu bộ lọc", "Filter saved"), Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(DiscordI18n.t("Hủy", "Cancel"), null)
                    .create();
            DiscordAppLock.secureDialog(dlg);
            DiscordAppLock.trackOwnedDialog(dlg);
            dlg.show();
        } else if ("cache".equals(id)) {
            final Context appCtx = host.getApplicationContext();
            new Thread(() -> {
                final long bytes = DiscordWindowController.measureCacheBytes(appCtx);
                final String mb = String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
                host.runOnUiThread(() -> {
                    if (host.isFinishing() || host.isDestroyed()) return;
                    AlertDialog dlg = new AlertDialog.Builder(host)
                            .setTitle(DiscordI18n.t("Dọn bộ nhớ đệm an toàn", "Safe Cache Cleaner"))
                            .setMessage(DiscordI18n.t(
                                    "Dung lượng cache tạm: " + mb + "\nChỉ dọn cache ứng dụng, không ảnh hưởng đăng nhập.",
                                    "Temporary cache size: " + mb + "\nOnly app cache is cleared; login session stays untouched."))
                            .setPositiveButton(DiscordI18n.t("Dọn ngay", "Clear Now"), (d, w) ->
                                    new Thread(() -> {
                                        final long freed = DiscordWindowController.clearCacheSafe(appCtx);
                                        host.runOnUiThread(() -> Toast.makeText(host,
                                                DiscordI18n.t("Đã giải phóng " + (freed / 1024) + " KB", "Freed " + (freed / 1024) + " KB"),
                                                Toast.LENGTH_SHORT).show());
                                    }, "DiscordX0R-CacheClear").start())
                            .setNegativeButton(DiscordI18n.t("Đóng", "Close"), null)
                            .create();
                    DiscordAppLock.secureDialog(dlg);
                    DiscordAppLock.trackOwnedDialog(dlg);
                    dlg.show();
                });
            }, "DiscordX0R-CacheMeasure").start();
        } else if ("diag".equals(id)) {
            String dump = DiscordLogger.buildDiagnosticsText(host);
            AlertDialog dlg = new AlertDialog.Builder(host)
                    .setTitle(DiscordI18n.t("Chẩn đoán Discord X0R", "Discord X0R Diagnostics"))
                    .setMessage(dump)
                    .setPositiveButton(DiscordI18n.t("Chép (đã ẩn token)", "Copy Redacted"), (d, w) -> {
                        DiscordRuntime.copySensitiveToClipboard(host, "Discord X0R Diagnostics", dump);
                        Toast.makeText(host, DiscordI18n.t("Đã chép an toàn", "Copied securely"), Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(DiscordI18n.t("Đóng", "Close"), null)
                    .create();
            DiscordAppLock.secureDialog(dlg);
            DiscordAppLock.trackOwnedDialog(dlg);
            dlg.show();
        } else if ("backup".equals(id)) {
            String[] opts = {
                    DiscordI18n.t("Xuất ra tệp JSON (SAF)", "Export to JSON File (SAF)"),
                    DiscordI18n.t("Nhập từ tệp JSON (SAF)", "Import from JSON File (SAF)"),
                    DiscordI18n.t("Sao chép JSON vào khay nhớ tạm", "Copy JSON to Clipboard")
            };
            AlertDialog dlg = new AlertDialog.Builder(host)
                    .setTitle(DiscordI18n.t("Sao lưu & Khôi phục JSON", "JSON Backup & Restore"))
                    .setItems(opts, (d, which) -> {
                        if (which == 0 && host instanceof DiscordSettingsActivity) ((DiscordSettingsActivity) host).launchSafExportJson();
                        else if (which == 1 && host instanceof DiscordSettingsActivity) ((DiscordSettingsActivity) host).launchSafImportJson();
                        else if (which == 2) {
                            DiscordRuntime.copySensitiveToClipboard(host, "Discord X0R JSON", DiscordSettings.exportJson());
                            Toast.makeText(host, DiscordI18n.t("Đã chép JSON an toàn", "JSON copied securely"), Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton(DiscordI18n.t("Đóng", "Close"), null)
                    .create();
            DiscordAppLock.secureDialog(dlg);
            DiscordAppLock.trackOwnedDialog(dlg);
            dlg.show();
        } else if ("reset".equals(id)) {
            AlertDialog dlg = new AlertDialog.Builder(host)
                    .setTitle(DiscordI18n.t("Đặt lại mặc định?", "Reset Defaults?"))
                    .setMessage(DiscordI18n.t("Mọi cài đặt thường sẽ về mặc định. Khóa AppLock & PIN vẫn được giữ nguyên.",
                            "Non-security settings will reset. App Lock & PIN stay intact."))
                    .setPositiveButton(DiscordI18n.t("Đặt lại", "Reset"), (d, w) -> {
                        DiscordSettings.resetNonSecurityDefaults();
                        rebuildUi();
                        DiscordRuntime.refreshActiveWindow();
                    })
                    .setNegativeButton(DiscordI18n.t("Hủy", "Cancel"), null)
                    .create();
            DiscordAppLock.secureDialog(dlg);
            DiscordAppLock.trackOwnedDialog(dlg);
            dlg.show();
        }
    }

    private void showDisplayStudio() {
        LinearLayout body = new LinearLayout(host);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(18), dp(14), dp(18), dp(14));

        TextView dLbl = new TextView(host);
        dLbl.setText(DiscordI18n.t("Độ tối OLED Dimmer: ", "OLED Night Dimmer: ") + DiscordSettings.getDimmerIntensityPct() + "%");
        dLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        body.addView(dLbl);

        AuroraComponents.AuroraSlider dSlider = new AuroraComponents.AuroraSlider(
                host, aurora, 0, 65, 1, DiscordSettings.getDimmerIntensityPct());
        dSlider.setOnSliderChangeListener((val, fromUser) -> {
            DiscordSettings.setDimmerIntensityPct(val);
            dLbl.setText(DiscordI18n.t("Độ tối OLED Dimmer: ", "OLED Night Dimmer: ") + val + "%");
            DiscordRuntime.refreshActiveWindow();
            DiscordWindowController.applyNightDimmerToDialog(host, DiscordSettingsDialog.this);
        });
        body.addView(dSlider);

        LinearLayout warmRow = new LinearLayout(host);
        warmRow.setOrientation(LinearLayout.HORIZONTAL);
        warmRow.setGravity(Gravity.CENTER_VERTICAL);
        warmRow.setPadding(0, dp(10), 0, 0);
        TextView wLbl = new TextView(host);
        wLbl.setText(DiscordI18n.t("Ánh sáng ấm chống mỏi mắt", "Warm amber tint"));
        wLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        warmRow.addView(wLbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        AuroraComponents.AuroraSwitch warmSw = new AuroraComponents.AuroraSwitch(host, aurora, DiscordSettings.isDimmerWarm());
        warmSw.setOnCheckedChangeListener((b, ch) -> {
            DiscordSettings.setDimmerWarm(ch);
            DiscordRuntime.refreshActiveWindow();
            DiscordWindowController.applyNightDimmerToDialog(host, DiscordSettingsDialog.this);
        });
        warmRow.addView(warmSw);
        body.addView(warmRow);

        LinearLayout nightRow = new LinearLayout(host);
        nightRow.setOrientation(LinearLayout.HORIZONTAL);
        nightRow.setGravity(Gravity.CENTER_VERTICAL);
        nightRow.setPadding(0, dp(8), 0, 0);
        TextView nLbl = new TextView(host);
        nLbl.setText(DiscordI18n.t("Tự bật dịu mắt ban đêm (20h–07h)", "Auto-enable at night (20:00–07:00)"));
        nLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        nightRow.addView(nLbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        AuroraComponents.AuroraSwitch nightSw = new AuroraComponents.AuroraSwitch(host, aurora, DiscordSettings.isDimmerAutoNight());
        nightSw.setOnCheckedChangeListener((b, ch) -> {
            DiscordSettings.setDimmerAutoNight(ch);
            DiscordRuntime.refreshActiveWindow();
            DiscordWindowController.applyNightDimmerToDialog(host, DiscordSettingsDialog.this);
        });
        nightRow.addView(nightSw);
        body.addView(nightRow);

        TextView aLbl = new TextView(host);
        aLbl.setText(DiscordI18n.t("Tốc độ hoạt ảnh native: ", "Native Animation Scale: ") + DiscordSettings.getAnimSpeedPct() + "%");
        aLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        aLbl.setPadding(0, dp(12), 0, 0);
        body.addView(aLbl);

        AuroraComponents.AuroraSlider aSlider = new AuroraComponents.AuroraSlider(
                host, aurora, 10, 150, 5, DiscordSettings.getAnimSpeedPct());
        aSlider.setOnSliderChangeListener((val, fromUser) -> {
            DiscordSettings.setAnimSpeedPct(val);
            aLbl.setText(DiscordI18n.t("Tốc độ hoạt ảnh native: ", "Native Animation Scale: ") + val + "%");
        });
        body.addView(aSlider);

        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(DiscordI18n.t("Dịu mắt OLED & Tốc độ hoạt ảnh", "OLED Dimmer & Animation Studio"))
                .setView(body)
                .setPositiveButton(DiscordI18n.t("Xong", "Done"), (d, w) -> rebuildUi())
                .create();
        DiscordAppLock.secureDialog(dlg);
        DiscordAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private void showAppLockStudio() {
        String[] actions = {
                DiscordI18n.t("Đặt / Đổi mã PIN riêng (PBKDF2-100k)", "Set / Change Custom PIN (PBKDF2-100k)"),
                DiscordI18n.t("Xóa mã PIN riêng", "Remove Custom PIN"),
                DiscordI18n.t("Thời gian khóa lại: " + DiscordSettings.getLockTimeoutSeconds() + "s (Đổi)",
                        "Lock grace timeout: " + DiscordSettings.getLockTimeoutSeconds() + "s (Cycle)"),
                DiscordI18n.t("Che Đa nhiệm khi bật Khóa: " + (DiscordSettings.isRecentsShieldWithLockEnabled() ? "BẬT" : "TẮT"),
                        "Recents shield with Lock: " + (DiscordSettings.isRecentsShieldWithLockEnabled() ? "ON" : "OFF"))
        };
        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(DiscordI18n.t("Cấu hình Khóa ứng dụng", "App Lock & Security Studio"))
                .setItems(actions, (d, which) -> {
                    if (which == 0) {
                        DiscordAppLock.confirmSensitiveChange(host, this::promptSetPin, null);
                    } else if (which == 1) {
                        DiscordAppLock.confirmSensitiveChange(host, () -> {
                            DiscordAppLock.clearCustomPin();
                            if (DiscordAppLock.isLockEnabled() && !DiscordAppLock.isSystemAuthenticatorAvailable(host)) {
                                DiscordSettings.setFeatureToggledOn(DiscordPatchFeature.BIOMETRIC_APP_LOCK, false);
                                DiscordAppLock.markSessionUnlocked();
                                Toast.makeText(host,
                                        DiscordI18n.t("Đã xóa PIN; tự tắt Khóa vì không có khóa hệ thống",
                                                "PIN removed; App Lock disabled (no system biometric/PIN)"),
                                        Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(host, DiscordI18n.t("Đã xóa mã PIN", "Custom PIN removed"), Toast.LENGTH_SHORT).show();
                            }
                            rebuildUi();
                        }, null);
                    } else if (which == 2) {
                        DiscordAppLock.confirmSensitiveChange(host, () -> {
                            int cur = DiscordSettings.getLockTimeoutSeconds();
                            int next = cur == 0 ? 15 : (cur == 15 ? 60 : (cur == 60 ? 300 : 0));
                            DiscordSettings.setLockTimeoutSeconds(next);
                            Toast.makeText(host, DiscordI18n.t("Khóa lại sau: " + next + "s", "Grace timeout: " + next + "s"),
                                    Toast.LENGTH_SHORT).show();
                            rebuildUi();
                        }, null);
                    } else if (which == 3) {
                        DiscordAppLock.confirmSensitiveChange(host, () -> {
                            boolean next = !DiscordSettings.isRecentsShieldWithLockEnabled();
                            DiscordSettings.setRecentsShieldWithLockEnabled(next);
                            DiscordRuntime.refreshActiveWindow();
                            rebuildUi();
                        }, null);
                    }
                })
                .setNegativeButton(DiscordI18n.t("Đóng", "Close"), null)
                .create();
        DiscordAppLock.secureDialog(dlg);
        DiscordAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private void promptSetPin() {
        LinearLayout wrap = new LinearLayout(host);
        wrap.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(18);
        wrap.setPadding(pad, dp(10), pad, 0);

        EditText input = new EditText(host);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(12)});
        input.setHint(DiscordI18n.t("Nhập 4–12 chữ số...", "Enter 4–12 digits..."));
        wrap.addView(input);

        EditText confirm = new EditText(host);
        confirm.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        confirm.setFilters(new InputFilter[]{new InputFilter.LengthFilter(12)});
        confirm.setHint(DiscordI18n.t("Nhập lại mã PIN để xác nhận...", "Confirm PIN..."));
        wrap.addView(confirm);

        AlertDialog dlg = new AlertDialog.Builder(host)
                .setTitle(DiscordI18n.t("Đặt mã PIN Discord X0R", "Set Discord X0R PIN"))
                .setView(wrap)
                .setPositiveButton(DiscordI18n.t("Lưu PIN", "Save PIN"), null)
                .setNegativeButton(DiscordI18n.t("Hủy", "Cancel"), null)
                .create();
        dlg.setOnShowListener(di -> dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String pin = input.getText() != null ? input.getText().toString() : "";
            String pin2 = confirm.getText() != null ? confirm.getText().toString() : "";
            if (pin.length() < 4) {
                Toast.makeText(host.getApplicationContext(),
                        DiscordI18n.t("PIN tối thiểu 4 số", "PIN must be at least 4 digits"), Toast.LENGTH_SHORT).show();
                return;
            }
            if (!pin.equals(pin2)) {
                Toast.makeText(host.getApplicationContext(),
                        DiscordI18n.t("Hai mã PIN không khớp", "PIN entries do not match"), Toast.LENGTH_SHORT).show();
                return;
            }
            v.setEnabled(false);
            new Thread(() -> {
                boolean saved = DiscordAppLock.setCustomPin(pin);
                host.runOnUiThread(() -> {
                    v.setEnabled(true);
                    if (saved) {
                        dlg.dismiss();
                        Toast.makeText(host.getApplicationContext(),
                                DiscordI18n.t("Đã lưu PIN PBKDF2-100k", "PBKDF2-100k PIN saved"), Toast.LENGTH_SHORT).show();
                        if (!host.isFinishing() && !host.isDestroyed()) rebuildUi();
                    }
                });
            }, "DiscordX0R-PinSet").start();
        }));
        DiscordAppLock.secureDialog(dlg);
        DiscordAppLock.trackOwnedDialog(dlg);
        dlg.show();
    }

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(host);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        card.setBackground(AuroraGraphics.makeGlassCard(host, aurora, false, false, 0));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        card.setLayoutParams(lp);
        return card;
    }

    private View buildFooter() {
        TextView foot = new TextView(host);
        foot.setText("Discord X0R • Aurora X0R v2 • Zero Nitro Paywall Bypass • 100% Non-Root");
        foot.setTextColor(aurora.textSecondary);
        foot.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, dp(18), 0, dp(8));
        return foot;
    }

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, host.getResources().getDisplayMetrics()));
    }
}
