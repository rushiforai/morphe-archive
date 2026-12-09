// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditSettingsDialog.java
// Java / Android API 26+ / Aurora X0R v4.0 Control Hub for Reddit X0R (96 Global Languages + 9 RTL + Support Center)

package app.zaxor.extension.reddit;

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
public final class RedditSettingsDialog extends Dialog {

    private static final int ACCENT_ORANGERED = Color.parseColor("#FF4500");
    private static final int ACCENT_EMBER = Color.parseColor("#F97316");
    private static final int ACCENT_CORAL = Color.parseColor("#FF6B35");

    private final Activity host;
    private AuroraConfig auroraConfig;
    private AuroraTokens.AuroraPalette aurora;
    private LinearLayout rootContainer;
    private LinearLayout featureListContainer;
    private LinearLayout heroHolder;
    private FrameLayout chipStripHolder;
    private String searchQuery = "";
    private String activeFilter = "ALL";

    public RedditSettingsDialog(Activity activity) {
        super(activity, android.R.style.Theme_Material_NoActionBar);
        this.host = activity;
    }

    private AuroraTokens.BrandSpec redditBrandSpec() {
        return new AuroraTokens.BrandSpec(
                "Reddit X0R",
                "Zero-Ad, Privacy & Reader Control Suite",
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(host),
                ACCENT_ORANGERED,
                ACCENT_EMBER,
                ACCENT_CORAL,
                "https://github.com/k4z3x0r/kazexor-patches",
                new String[]{
                        "Aurora X0R v4.0 UI Engine (5-Mode Theme Studio, Follow System, 96 Global Languages, 9 RTL & Support Center)",
                        "31 verified non-root patches for Reddit 2026.49+: GraphQL Ad/Telemetry Interceptor, Outbound Link & Share Sanitizer, AutoMod & Keyword Filters, Clean UI & Side-by-Side Clone",
                        "Strict Ethics: Paid Reddit Premium / Account Entitlements remain strictly untouched",
                        "GPL-3.0 credits: jkennethcarino/adobo, bin0culars/bin0culars-patches, bryceaspringfield/morphe, warleysr/reddit-nsfw-blocker, ineednotitle/Proteus-Patches, henr1klmb/henr1k-patches, Santodan/santodan-patches & TahmidSummy/proxy-patches"
                }
        );
    }

    private boolean isViUi() {
        return RedditI18n.isVietnamese();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, redditBrandSpec());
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
        aurora = AuroraTokens.resolve(host, auroraConfig, redditBrandSpec());
        Window w = getWindow();
        if (w != null) AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
        if (AuroraConfig.hasLanguageModeStored(host)) {
            String globalLang = AuroraConfig.getLanguageMode(host);
            if (!globalLang.equals(RedditSettings.getLanguage())) {
                RedditSettings.setLanguage(globalLang);
            }
        }
        AuroraI18n.applyLayoutDirection(rootContainer, AuroraI18n.resolveForAurora(host, RedditI18n.isVietnamese()));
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

        if (RedditLogger.isSafeModeActive()) body.addView(buildSafeModeBanner());
        body.addView(buildMasterPauseCard());
        body.addView(buildSectionLabel(RedditI18n.t("Quick Studios & Tools", "Công cụ & Tiện ích nhanh")));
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
    }

    private void rebuildHeroDashboard() {
        if (heroHolder == null) return;
        heroHolder.removeAllViews();
        View hero = AuroraHubChrome.buildHeroDashboard(
                host, redditBrandSpec(), auroraConfig, aurora,
                RedditSettings.getActiveFeatureCount(), RedditSettings.getAppliedCount(),
                isViUi(), this::rebuildUi, this::dismiss);
        heroHolder.addView(hero, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private View buildSafeModeBanner() {
        LinearLayout card = makeCard(aurora.danger);
        TextView msg = new TextView(host);
        msg.setText(RedditI18n.t(
                "CrashGuard Safe Mode is active after repeated crashes. All hooks are paused.",
                "Chế độ An toàn CrashGuard đang bật sau nhiều lần lỗi. Toàn bộ hook đã tạm dừng."));
        msg.setTextColor(aurora.textPrimary);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        card.addView(msg);
        TextView btn = AuroraComponents.makeButton(host, aurora, RedditI18n.t("Exit Safe Mode", "Thoát An toàn"), 2, v -> {
            RedditLogger.clearSafeMode();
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
        title.setText(RedditI18n.t("Master Pause (Bypass all live hooks)", "Tạm dừng toàn bộ hook tức thì"));
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(title);

        TextView desc = new TextView(host);
        desc.setText(RedditI18n.t(
                "Temporarily restore stock Reddit behavior without losing your toggles.",
                "Tạm trả Reddit về hành vi gốc mà không mất cài đặt đã bật."));
        desc.setTextColor(aurora.textSecondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        texts.addView(desc);

        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, RedditSettings.isMasterPaused());
        sw.setOnCheckedChangeListener((b, checked) -> {
            RedditSettings.setMasterPaused(checked);
            rebuildHeroDashboard();
            RedditRuntime.refreshActiveWindow();
        });
        card.setOnClickListener(v -> sw.toggle());
        card.addView(sw);
        return card;
    }

    private View buildQuickStudiosGrid() {
        LinearLayout grid = new LinearLayout(host);
        grid.setOrientation(LinearLayout.VERTICAL);

        String[][] items = {
                {"filters", RedditI18n.t("Keyword & AutoMod", "Bộ lọc & AutoMod"), RedditSettings.getAutoModMode().toUpperCase(Locale.ROOT)},
                {"profiles", RedditI18n.t("Quick Profiles", "Hồ sơ nhanh"), RedditI18n.t("1-tap + Undo", "1 chạm + Hoàn tác")},
                {"display", RedditI18n.t("OLED & 120Hz+", "OLED & 120Hz+"), RedditSettings.getDimmerLevel() + "% " + RedditI18n.t("dimmer", "lọc sáng")},
                {"diag", RedditI18n.t("Diagnostics", "Chẩn đoán"), RedditI18n.t("Redacted logs", "Log ẩn danh")},
                {"backup", RedditI18n.t("JSON Backup", "Sao lưu JSON"), RedditI18n.t("Export / Import", "Xuất / Nhập")},
                {"about", RedditI18n.t("About & GPL", "Thông tin & GPL"), "v" + BuildConfig.BUNDLE_VERSION}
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
        if ("filters".equals(id)) {
            showFiltersDialog();
        } else if ("profiles".equals(id)) {
            showProfilesDialog();
        } else if ("display".equals(id)) {
            showDisplayDialog();
        } else if ("diag".equals(id)) {
            String dump = RedditLogger.dumpDiagnostics();
            new AlertDialog.Builder(host)
                    .setTitle(RedditI18n.t("Reddit X0R Diagnostics", "Chẩn đoán Reddit X0R"))
                    .setMessage(dump)
                    .setPositiveButton(RedditI18n.t("Copy", "Sao chép"), (d, w) -> {
                        RedditRuntime.copySensitiveToClipboard(host, "Reddit X0R Diagnostics", dump);
                        Toast.makeText(host, RedditI18n.t("Copied redacted diagnostics", "Đã chép nhật ký đã lọc"), Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(RedditI18n.t("Close", "Đóng"), null)
                    .show();
        } else if ("backup".equals(id)) {
            showBackupDialog();
        } else if ("about".equals(id)) {
            AuroraAboutDialog.show(host, redditBrandSpec(),
                    RedditSettings.getActiveFeatureCount(), RedditSettings.getAppliedCount(), isViUi());
        }
    }

    private void showFiltersDialog() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(12), dp(18), dp(8));

        TextView amLbl = new TextView(host);
        amLbl.setText(RedditI18n.t("AutoModerator & Bot Mode (collapse / hide / off):", "Chế độ AutoMod & Bot (collapse / hide / off):"));
        box.addView(amLbl);
        EditText amEdit = new EditText(host);
        amEdit.setText(RedditSettings.getAutoModMode());
        box.addView(amEdit);

        TextView kwLbl = new TextView(host);
        kwLbl.setText(RedditI18n.t("Blocked keywords (comma-separated):", "Từ khóa chặn (cách nhau dấu phẩy):"));
        box.addView(kwLbl);
        EditText kwEdit = new EditText(host);
        kwEdit.setText(RedditSettings.getBlockedKeywordsCsv());
        box.addView(kwEdit);

        TextView subLbl = new TextView(host);
        subLbl.setText(RedditI18n.t("Blocked subreddits (e.g. politics, pics):", "Subreddit chặn (vd: politics, pics):"));
        box.addView(subLbl);
        EditText subEdit = new EditText(host);
        subEdit.setText(RedditSettings.getBlockedSubredditsCsv());
        box.addView(subEdit);

        TextView authLbl = new TextView(host);
        authLbl.setText(RedditI18n.t("Blocked authors (comma-separated):", "Tác giả chặn (cách nhau dấu phẩy):"));
        box.addView(authLbl);
        EditText authEdit = new EditText(host);
        authEdit.setText(RedditSettings.getBlockedAuthorsCsv());
        box.addView(authEdit);

        new AlertDialog.Builder(host)
                .setTitle(RedditI18n.t("Keyword, Subreddit & AutoMod Filters", "Bộ lọc từ khóa, Subreddit & AutoMod"))
                .setView(box)
                .setPositiveButton(RedditI18n.t("Save", "Lưu"), (d, w) -> {
                    RedditSettings.setAutoModMode(amEdit.getText().toString().trim().toLowerCase(Locale.ROOT));
                    RedditSettings.setBlockedKeywordsCsv(kwEdit.getText().toString());
                    RedditSettings.setBlockedSubredditsCsv(subEdit.getText().toString());
                    RedditSettings.setBlockedAuthorsCsv(authEdit.getText().toString());
                    rebuildUi();
                    Toast.makeText(host, RedditI18n.t("Filters updated", "Đã cập nhật bộ lọc"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(RedditI18n.t("Cancel", "Hủy"), null)
                .show();
    }

    private void showProfilesDialog() {
        RedditSettings.QuickProfile[] vals = RedditSettings.QuickProfile.values();
        String[] labels = new String[vals.length + (RedditSettings.canUndoProfile() ? 1 : 0)];
        for (int i = 0; i < vals.length; i++) {
            labels[i] = RedditI18n.t(vals[i].en, vals[i].vi);
        }
        if (RedditSettings.canUndoProfile()) {
            labels[vals.length] = RedditI18n.t("Undo Last Profile", "Hoàn tác hồ sơ vừa chọn");
        }
        new AlertDialog.Builder(host)
                .setTitle(RedditI18n.t("Quick Profiles", "Hồ sơ nhanh"))
                .setItems(labels, (d, which) -> {
                    if (which < vals.length) {
                        RedditSettings.applyProfile(vals[which]);
                    } else {
                        RedditSettings.undoLastProfile();
                    }
                    RedditRuntime.refreshActiveWindow();
                    rebuildUi();
                })
                .setNegativeButton(RedditI18n.t("Cancel", "Hủy"), null)
                .show();
    }

    private void showDisplayDialog() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(12), dp(18), dp(8));

        final TextView pctLbl = new TextView(host);
        pctLbl.setText(RedditI18n.t("OLED Dimmer: ", "Lọc ánh sáng OLED: ") + RedditSettings.getDimmerLevel() + "%");
        box.addView(pctLbl);

        SeekBar sb = new SeekBar(host);
        sb.setMax(65);
        sb.setProgress(RedditSettings.getDimmerLevel());
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int p, boolean u) {
                pctLbl.setText(RedditI18n.t("OLED Dimmer: ", "Lọc ánh sáng OLED: ") + p + "%");
                if (u) {
                    RedditSettings.setDimmerLevel(p);
                    RedditRuntime.refreshActiveWindow();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        box.addView(sb);

        CheckBox warm = new CheckBox(host);
        warm.setText(RedditI18n.t("Warm amber tint", "Tông hổ phách dịu mắt"));
        warm.setChecked(RedditSettings.isDimmerWarm());
        warm.setOnCheckedChangeListener((b, c) -> { RedditSettings.setDimmerWarm(c); RedditRuntime.refreshActiveWindow(); });
        box.addView(warm);

        CheckBox awake = new CheckBox(host);
        awake.setText(RedditI18n.t("Keep screen awake", "Giữ màn hình luôn sáng"));
        awake.setChecked(RedditSettings.isKeepAwakeEnabled());
        awake.setOnCheckedChangeListener((b, c) -> { RedditSettings.setKeepAwakeEnabled(c); RedditRuntime.refreshActiveWindow(); });
        box.addView(awake);

        CheckBox rr = new CheckBox(host);
        rr.setText(RedditI18n.t("Force max refresh rate (120Hz+)", "Ép tần số quét tối đa (120Hz+)"));
        rr.setChecked(RedditSettings.isMaxRefreshEnabled());
        rr.setOnCheckedChangeListener((b, c) -> { RedditSettings.setMaxRefreshEnabled(c); RedditRuntime.refreshActiveWindow(); });
        box.addView(rr);

        new AlertDialog.Builder(host)
                .setTitle(RedditI18n.t("Display Comfort & Refresh Rate", "Dịu mắt OLED & Tần số quét"))
                .setView(box)
                .setPositiveButton(RedditI18n.t("Done", "Xong"), (d, w) -> rebuildUi())
                .show();
    }

    private void showBackupDialog() {
        String[] opts = {
                RedditI18n.t("Copy JSON to clipboard", "Chép JSON vào bộ nhớ tạm"),
                RedditI18n.t("Export JSON to file (SAF)", "Xuất tệp JSON (SAF)"),
                RedditI18n.t("Import JSON from file (SAF)", "Nhập tệp JSON (SAF)")
        };
        new AlertDialog.Builder(host)
                .setTitle(RedditI18n.t("JSON Backup & Restore", "Sao lưu & Khôi phục JSON"))
                .setItems(opts, (d, which) -> {
                    if (which == 0) {
                        RedditRuntime.copySensitiveToClipboard(host, "Reddit X0R Backup", RedditSettings.exportJson());
                        Toast.makeText(host, RedditI18n.t("Copied JSON backup", "Đã chép bản sao lưu JSON"), Toast.LENGTH_SHORT).show();
                    } else if (which == 1 && host instanceof RedditSettingsActivity) {
                        ((RedditSettingsActivity) host).launchSafExportJson();
                    } else if (which == 2 && host instanceof RedditSettingsActivity) {
                        ((RedditSettingsActivity) host).launchSafImportJson();
                    }
                })
                .setNegativeButton(RedditI18n.t("Cancel", "Hủy"), null)
                .show();
    }

    private View buildSearchBar() {
        EditText et = new EditText(host);
        et.setHint(RedditI18n.t("Search 31 Reddit X0R features...", "Tìm 31 tính năng Reddit X0R..."));
        et.setText(searchQuery);
        et.setTextColor(aurora.textPrimary);
        et.setHintTextColor(aurora.textSecondary);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        et.setPadding(dp(12), dp(10), dp(12), dp(10));
        et.setBackground(AuroraGraphics.makeGlassCard(host, aurora, false, false, 0));
        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                searchQuery = s == null ? "" : s.toString();
                renderFeatureList();
            }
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
                {"ALL", RedditI18n.t("All", "Tất cả")},
                {"PRIVACY", RedditI18n.t("Privacy & Ads", "Riêng tư & Ads")},
                {"FEED", RedditI18n.t("Feed & Filters", "Feed & Bộ lọc")},
                {"UI", RedditI18n.t("Interface", "Giao diện")},
                {"BEHAVIOR", RedditI18n.t("Behavior", "Hành vi")},
                {"SYSTEM", RedditI18n.t("System", "Hệ thống")}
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
                bg.setColor(ACCENT_ORANGERED);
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
        String q = searchQuery.trim().toLowerCase(Locale.ROOT);
        for (RedditPatchFeature f : RedditPatchFeature.values()) {
            if (!"ALL".equals(activeFilter) && !activeFilter.equals(f.category.name())) continue;
            if (!q.isEmpty()) {
                String hay = (f.titleEn + " " + f.titleVi + " " + f.descEn + " " + f.descVi + " " + f.featureId).toLowerCase(Locale.ROOT);
                if (!hay.contains(q)) continue;
            }
            featureListContainer.addView(buildFeatureCard(f));
        }
    }

    private View buildFeatureCard(RedditPatchFeature f) {
        boolean applied = RedditSettings.isApplied(f);
        LinearLayout card = makeCard(0);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout texts = new LinearLayout(host);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(host);
        String badge = !applied ? " [Not Patched]" : (f.requiresRestart ? " [Restart]" : "");
        title.setText(RedditI18n.t(f.titleEn, f.titleVi) + badge);
        title.setTextColor(applied ? aurora.textPrimary : aurora.textSecondary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(title);

        TextView desc = new TextView(host);
        desc.setText(RedditI18n.t(f.descEn, f.descVi));
        desc.setTextColor(aurora.textSecondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        texts.addView(desc);

        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (applied) {
            AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, RedditSettings.isFeatureToggledOn(f));
            sw.setOnCheckedChangeListener((b, checked) -> {
                RedditSettings.setFeatureEnabled(f, checked);
                rebuildHeroDashboard();
                RedditRuntime.refreshActiveWindow();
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
