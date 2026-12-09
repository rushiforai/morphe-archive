// extensions/whatsapp/src/main/java/app/zaxor/extension/whatsapp/WhatsAppSettingsDialog.java
// Java / Android API 26+ / Aurora X0R v3.5 Control Hub for WhatsApp X0R (53 Global Languages + RTL + Support Center)

package app.zaxor.extension.whatsapp;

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
public final class WhatsAppSettingsDialog extends Dialog {

    private static final int ACCENT_GREEN = Color.parseColor("#25D366");
    private static final int ACCENT_TEAL = Color.parseColor("#128C7E");
    private static final int ACCENT_MINT = Color.parseColor("#34B7F1");

    private final Activity host;
    private AuroraConfig auroraConfig;
    private AuroraTokens.AuroraPalette aurora;
    private LinearLayout rootContainer;
    private LinearLayout featureListContainer;
    private LinearLayout heroHolder;
    private FrameLayout chipStripHolder;
    private String searchQuery = "";
    private String activeFilter = "ALL";

    public WhatsAppSettingsDialog(Activity activity) {
        super(activity, android.R.style.Theme_Material_NoActionBar);
        this.host = activity;
    }

    private AuroraTokens.BrandSpec whatsappBrandSpec() {
        return new AuroraTokens.BrandSpec(
                "WhatsApp X0R",
                "Stealth Privacy & Clean Chat Suite",
                BuildConfig.BUNDLE_VERSION,
                AuroraHubChrome.resolveHostVersion(host),
                ACCENT_GREEN,
                ACCENT_TEAL,
                ACCENT_MINT,
                "https://github.com/k4z3x0r/kazexor-patches",
                new String[]{
                        "Aurora X0R v3.5 UI Engine (5-Mode Theme Studio, Follow System, 53 Global Languages, RTL & Support Center)",
                        "36 non-root patches for WhatsApp 2.26.47.82: Live Anti-Revoke, Hide Blue Ticks, Hide Typing, Freeze Last Seen, Remove Meta AI, HD Media, Falco Blocker, MicroG & Wave V Safety/UX/A11y Guards",
                        "Strict Privacy Ethics: Sender View-Once ephemeral privacy & platform integrity protections are preserved untouched",
                        "GPL-3.0 credits: mich111discord/MightyMichs-Patches, BOPBOP-glitch/WhatsApp-share & MorpheApp"
                }
        );
    }

    private boolean isViUi() {
        return WhatsAppI18n.isVietnamese();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        auroraConfig = AuroraConfig.load(host);
        aurora = AuroraTokens.resolve(host, auroraConfig, whatsappBrandSpec());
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
        aurora = AuroraTokens.resolve(host, auroraConfig, whatsappBrandSpec());
        Window w = getWindow();
        if (w != null) AuroraMotion.applyWindowChrome(w, aurora, auroraConfig);
        if (AuroraConfig.hasLanguageModeStored(host)) {
            String globalLang = AuroraConfig.getLanguageMode(host);
            if (!globalLang.equals(WhatsAppSettings.getLanguage())) {
                WhatsAppSettings.setLanguage(globalLang);
            }
        }
        AuroraI18n.applyLayoutDirection(rootContainer, AuroraI18n.resolveForAurora(host, WhatsAppI18n.isVietnamese()));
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

        if (WhatsAppLogger.isSafeModeActive()) body.addView(buildSafeModeBanner());
        body.addView(buildMasterPauseCard());
        body.addView(buildSectionLabel(WhatsAppI18n.t("Quick Studios & Tools", "Công cụ & Tiện ích nhanh")));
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
        WhatsAppWindowController.applyNightDimmerToDialog(host, this);
    }

    private void rebuildHeroDashboard() {
        if (heroHolder == null) return;
        heroHolder.removeAllViews();
        View hero = AuroraHubChrome.buildHeroDashboard(
                host, whatsappBrandSpec(), auroraConfig, aurora,
                WhatsAppSettings.getActiveFeatureCount(), WhatsAppSettings.getAppliedCount(),
                isViUi(), this::rebuildUi, this::dismiss);
        heroHolder.addView(hero, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private View buildSafeModeBanner() {
        LinearLayout card = makeCard(aurora.danger);
        TextView msg = new TextView(host);
        msg.setText(WhatsAppI18n.t(
                "CrashGuard Safe Mode is active after repeated crashes. Non-security hooks are paused.",
                "Chế độ An toàn CrashGuard đang bật. Các hook thường đang tạm dừng."));
        msg.setTextColor(aurora.textPrimary);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        card.addView(msg);
        TextView btn = AuroraComponents.makeButton(host, aurora, WhatsAppI18n.t("Exit Safe Mode", "Thoát An toàn"), 2, v -> {
            WhatsAppLogger.clearSafeMode();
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
        title.setText(WhatsAppI18n.t("Master Pause (Bypass non-security hooks)", "Tạm dừng toàn bộ (Trừ bảo mật)"));
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(title);

        TextView desc = new TextView(host);
        desc.setText(WhatsAppI18n.t(
                "Temporarily restore stock WhatsApp behavior without losing your toggles.",
                "Tạm trả WhatsApp về hành vi gốc mà không mất cài đặt đã chọn."));
        desc.setTextColor(aurora.textSecondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        texts.addView(desc);

        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, WhatsAppSettings.isMasterPaused());
        sw.setOnCheckedChangeListener((b, checked) -> {
            WhatsAppSettings.setMasterPaused(checked);
            rebuildHeroDashboard();
            WhatsAppRuntime.refreshActiveWindow();
        });
        card.setOnClickListener(v -> sw.toggle());
        card.addView(sw);
        return card;
    }

    private View buildQuickStudiosGrid() {
        LinearLayout grid = new LinearLayout(host);
        grid.setOrientation(LinearLayout.VERTICAL);
        int notesCount = WhatsAppVaultStore.getNotes().size();
        int repliesCount = WhatsAppVaultStore.getBuiltInReplies(isViUi()).size() + WhatsAppVaultStore.getCustomReplies().size();
        int slashCount = WhatsAppWaveVHelpers.getSlashTemplates().size();

        String[][] items = {
                {"notes", WhatsAppI18n.t("Contact Notes", "Sổ ghi chú liên hệ"), notesCount + " " + WhatsAppI18n.t("offline", "cục bộ")},
                {"replies", WhatsAppI18n.t("Quick Replies", "Mẫu trả lời nhanh"), repliesCount + " " + WhatsAppI18n.t("templates", "mẫu sẵn")},
                {"slash_templates", WhatsAppI18n.t("Slash Templates", "Lệnh tắt /trả lời"), slashCount + " " + WhatsAppI18n.t("/commands", "lệnh tắt")},
                {"profiles", WhatsAppI18n.t("Quick Profiles", "Hồ sơ nhanh"), WhatsAppI18n.t("1-tap + Undo", "1 chạm + Hoàn tác")},
                {"display", WhatsAppI18n.t("OLED Dimmer", "Lọc dịu mắt OLED"), WhatsAppSettings.getDimmerLevel() + "% " + WhatsAppI18n.t("tint", "giảm sáng")},
                {"diag", WhatsAppI18n.t("Diagnostics", "Chẩn đoán"), WhatsAppI18n.t("Hits & redacted logs", "Hook & log ẩn danh")},
                {"cache", WhatsAppI18n.t("Cache Cleaner", "Dọn bộ nhớ đệm"), WhatsAppI18n.t("Safe NIO cleanup", "Dọn an toàn")},
                {"backup", WhatsAppI18n.t("JSON Backup", "Sao lưu JSON"), WhatsAppI18n.t("Export / Import", "Xuất / Nhập")},
                {"about", WhatsAppI18n.t("About & GPL", "Thông tin & GPL"), "v" + BuildConfig.BUNDLE_VERSION}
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
                tile.addView(s);

                tile.setOnClickListener(v -> openStudioModal(id));
                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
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
        LinearLayout bar = AuroraComponents.makeSearchBar(
                host, aurora,
                WhatsAppI18n.t("Search " + WhatsAppSettings.getAppliedCount() + " features…", "Tìm " + WhatsAppSettings.getAppliedCount() + " tính năng…"),
                searchQuery,
                new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
                    @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
                    @Override public void afterTextChanged(Editable s) {
                        searchQuery = s != null ? s.toString() : "";
                        renderFeatureList();
                    }
                });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        blp.setMarginEnd(dp(8));
        row.addView(bar, blp);

        TextView langChip = AuroraComponents.makeChip(host, aurora,
                "Aa " + AuroraI18n.chipLabel(WhatsAppSettings.getLanguage()), false, aurora.accentSecondary, v ->
                        AuroraLanguagePickerDialog.show(host, whatsappBrandSpec(), WhatsAppSettings.getLanguage(), chosen -> {
                            WhatsAppSettings.setLanguage(chosen);
                            rebuildUi();
                        }));
        row.addView(langChip);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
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
        addChip(row, WhatsAppI18n.t("All", "Tất cả"), "ALL", aurora.accent);
        addChip(row, WhatsAppI18n.t("Active", "Đang bật"), "ACTIVE", aurora.success);
        addChip(row, WhatsAppI18n.t("Inactive", "Đang tắt"), "INACTIVE", aurora.accentSecondary);
        addChip(row, WhatsAppI18n.t("★ Favorites", "★ Yêu thích"), "FAVORITES", 0xFFF59E0B);
        for (WhatsAppPatchFeature.Section sec : WhatsAppPatchFeature.Section.values()) {
            addChip(row, sec.title(), sec.name(), aurora.accent);
        }
        hsv.addView(row);
        chipStripHolder.addView(hsv);
    }

    private void addChip(LinearLayout row, String label, String key, int accent) {
        TextView chip = AuroraComponents.makeChip(host, aurora, label, key.equals(activeFilter), accent, v -> {
            if (!key.equals(activeFilter)) {
                activeFilter = key;
                refreshCategoryChips();
                renderFeatureList();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(6));
        row.addView(chip, lp);
    }

    private void renderFeatureList() {
        if (featureListContainer == null) return;
        featureListContainer.removeAllViews();
        String folded = WhatsAppI18n.foldForSearch(searchQuery);
        Set<String> favs = "FAVORITES".equals(activeFilter) ? AuroraConfig.getFavorites(host) : null;
        boolean isSmart = "ALL".equals(activeFilter) || "ACTIVE".equals(activeFilter)
                || "INACTIVE".equals(activeFilter) || "FAVORITES".equals(activeFilter);
        int shown = 0;

        for (WhatsAppPatchFeature.Section sec : WhatsAppPatchFeature.Section.values()) {
            if (!isSmart && !sec.name().equals(activeFilter)) continue;
            boolean header = false;
            for (WhatsAppPatchFeature f : WhatsAppPatchFeature.values()) {
                if (f.section != sec || !WhatsAppSettings.isApplied(f)) continue;
                String fid = "wa_" + f.featureId;
                boolean isOn = f.isBuildTimeOnly() || WhatsAppSettings.isFeatureToggledOn(f);
                if ("ACTIVE".equals(activeFilter) && !isOn) continue;
                if ("INACTIVE".equals(activeFilter) && isOn) continue;
                if ("FAVORITES".equals(activeFilter) && (favs == null || !favs.contains(fid))) continue;
                if (!WhatsAppI18n.matchesQuery(folded, f.titleEn, f.titleVi, f.descEn, f.descVi, f.featureId)) continue;
                if (!header) {
                    featureListContainer.addView(buildSectionLabel(sec.title()));
                    header = true;
                }
                featureListContainer.addView(buildFeatureRow(f));
                shown++;
            }
        }
        if (shown == 0) {
            TextView empty = new TextView(host);
            empty.setText(WhatsAppI18n.t("No matching features found.", "Không tìm thấy tính năng phù hợp."));
            empty.setTextColor(aurora.textSecondary);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(24), 0, dp(24));
            featureListContainer.addView(empty);
        }
    }

    private View buildFeatureRow(WhatsAppPatchFeature f) {
        LinearLayout card = makeCard(0);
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
        final String fid = "wa_" + f.featureId;
        View star = AuroraHubChrome.makeFavoriteStarButton(host, aurora, fid, () -> {
            if ("FAVORITES".equals(activeFilter)) renderFeatureList();
        });
        card.addView(star, new LinearLayout.LayoutParams(dp(48), dp(48)));

        if (f.isBuildTimeOnly()) {
            TextView tag = new TextView(host);
            tag.setText(WhatsAppI18n.t("APPLIED", "ĐÃ VÁ"));
            tag.setTextColor(AuroraTokens.ensureReadableInk(aurora.success, aurora.cardBase, 4.8));
            tag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            tag.setTypeface(Typeface.DEFAULT_BOLD);
            tag.setPadding(dp(10), dp(4), dp(10), dp(4));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(AuroraTokens.withAlpha(aurora.success, aurora.dark ? 40 : 28));
            bg.setCornerRadius(dp(10));
            tag.setBackground(bg);
            card.addView(tag);
        } else {
            AuroraComponents.AuroraSwitch sw = new AuroraComponents.AuroraSwitch(host, aurora, WhatsAppSettings.isFeatureToggledOn(f));
            sw.setOnCheckedChangeListener((b, checked) -> {
                AuroraConfig.recordRecent(host, fid);
                WhatsAppSettings.setFeatureEnabled(f, checked);
                rebuildHeroDashboard();
                WhatsAppRuntime.refreshActiveWindow();
            });
            card.setOnClickListener(v -> sw.toggle());
            card.addView(sw);
        }
        return card;
    }

    private void openStudioModal(String id) {
        switch (id) {
            case "notes": openNotesModal(); break;
            case "replies": openRepliesModal(); break;
            case "slash_templates": openSlashTemplatesManagerModal(); break;
            case "profiles": openProfilesModal(); break;
            case "display": openDimmerModal(); break;
            case "diag": openDiagnosticsModal(); break;
            case "cache": openCacheModal(); break;
            case "backup": openBackupModal(); break;
            case "about": AuroraAboutDialog.show(host, whatsappBrandSpec(), WhatsAppSettings.getActiveFeatureCount(), WhatsAppSettings.getAppliedCount(), isViUi()); break;
            default: break;
        }
    }

    private void openNotesModal() {
        List<WhatsAppVaultStore.ContactNote> notes = WhatsAppVaultStore.getNotes();
        AlertDialog.Builder b = new AlertDialog.Builder(host)
                .setTitle(WhatsAppI18n.t("Contact Notes Vault", "Sổ ghi chú liên hệ"));
        if (notes.isEmpty()) {
            b.setMessage(WhatsAppI18n.t("No offline notes yet.", "Chưa có ghi chú nào."));
        } else {
            String[] items = new String[notes.size()];
            for (int i = 0; i < notes.size(); i++) items[i] = notes.get(i).contact + "\n" + notes.get(i).body;
            b.setItems(items, (d, idx) -> {
                WhatsAppVaultStore.ContactNote n = notes.get(idx);
                new AlertDialog.Builder(host).setTitle(n.contact).setMessage(n.body)
                        .setPositiveButton(WhatsAppI18n.t("Copy", "Sao chép"), (sd, sw) -> WhatsAppRuntime.copySensitiveToClipboard(host, n.contact, n.body))
                        .setNegativeButton(WhatsAppI18n.t("Delete", "Xóa"), (sd, sw) -> { WhatsAppVaultStore.deleteNote(n.id); rebuildUi(); })
                        .show();
            });
        }
        b.setPositiveButton(WhatsAppI18n.t("Add Note", "Thêm"), (d, w) -> {
            LinearLayout box = new LinearLayout(host);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(18), dp(10), dp(18), dp(8));
            EditText cEt = new EditText(host); cEt.setHint(WhatsAppI18n.t("Contact name", "Tên liên hệ")); box.addView(cEt);
            EditText bEt = new EditText(host); bEt.setHint(WhatsAppI18n.t("Private note…", "Ghi chú riêng…")); box.addView(bEt);
            new AlertDialog.Builder(host).setTitle(WhatsAppI18n.t("New Contact Note", "Thêm ghi chú"))
                    .setView(box)
                    .setPositiveButton(WhatsAppI18n.t("Save", "Lưu"), (sd, sw) -> {
                        if (WhatsAppVaultStore.addNote(cEt.getText().toString(), bEt.getText().toString())) rebuildUi();
                    })
                    .setNegativeButton(WhatsAppI18n.t("Cancel", "Hủy"), null).show();
        });
        b.setNegativeButton(WhatsAppI18n.t("Close", "Đóng"), null).show();
    }

    private void openRepliesModal() {
        List<String> custom = WhatsAppVaultStore.getCustomReplies();
        List<String> builtIn = WhatsAppVaultStore.getBuiltInReplies(isViUi());
        String[] labels = new String[custom.size() + builtIn.size()];
        for (int i = 0; i < custom.size(); i++) labels[i] = "★ " + custom.get(i);
        for (int i = 0; i < builtIn.size(); i++) labels[custom.size() + i] = builtIn.get(i);
        new AlertDialog.Builder(host)
                .setTitle(WhatsAppI18n.t("Quick Reply Templates", "Kho mẫu trả lời nhanh"))
                .setItems(labels, (d, idx) -> {
                    String txt = idx < custom.size() ? custom.get(idx) : builtIn.get(idx - custom.size());
                    WhatsAppRuntime.copySensitiveToClipboard(host, "Quick Reply", txt);
                    Toast.makeText(host, WhatsAppI18n.t("Copied template", "Đã sao chép mẫu câu"), Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton(WhatsAppI18n.t("Add Custom", "Thêm mẫu"), (d, w) -> {
                    EditText et = new EditText(host);
                    new AlertDialog.Builder(host).setTitle(WhatsAppI18n.t("New Quick Reply", "Thêm mẫu nhanh"))
                            .setView(et)
                            .setPositiveButton(WhatsAppI18n.t("Save", "Lưu"), (sd, sw) -> {
                                if (WhatsAppVaultStore.addCustomReply(et.getText().toString())) rebuildUi();
                            })
                            .setNegativeButton(WhatsAppI18n.t("Cancel", "Hủy"), null).show();
                })
                .setNegativeButton(WhatsAppI18n.t("/Slash Commands", "Lệnh tắt /"), (d, w) -> openSlashTemplatesManagerModal())
                .setPositiveButton(WhatsAppI18n.t("Close", "Đóng"), null).show();
    }

    private void openSlashTemplatesManagerModal() {
        Map<String, String> templates = WhatsAppWaveVHelpers.getSlashTemplates();
        List<Map.Entry<String, String>> entries = new ArrayList<>(templates.entrySet());
        String[] labels = new String[entries.size()];
        for (int i = 0; i < entries.size(); i++) {
            labels[i] = entries.get(i).getKey() + "  →  " + entries.get(i).getValue();
        }
        new AlertDialog.Builder(host)
                .setTitle(WhatsAppI18n.t(
                        "Quick-Reply /Slash Templates (" + entries.size() + ")",
                        "Quản lý lệnh tắt /Trả lời nhanh (" + entries.size() + ")"))
                .setItems(labels, (d, idx) -> {
                    Map.Entry<String, String> sel = entries.get(idx);
                    String expanded = WhatsAppWaveVHelpers.expandQuickReplyIfActive(sel.getKey());
                    new AlertDialog.Builder(host)
                            .setTitle(sel.getKey())
                            .setMessage(sel.getValue())
                            .setPositiveButton(WhatsAppI18n.t("Copy Expanded", "Chép nội dung"), (sd, sw) -> {
                                WhatsAppRuntime.copySensitiveToClipboard(host, sel.getKey(), expanded);
                                Toast.makeText(host, WhatsAppI18n.t("Copied template", "Đã sao chép mẫu"), Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton(WhatsAppI18n.t("Delete", "Xóa"), (sd, sw) -> {
                                if (WhatsAppWaveVHelpers.removeSlashTemplate(sel.getKey())) {
                                    Toast.makeText(host, WhatsAppI18n.t("Deleted " + sel.getKey(), "Đã xóa " + sel.getKey()), Toast.LENGTH_SHORT).show();
                                    rebuildUi();
                                } else {
                                    Toast.makeText(host, WhatsAppI18n.t("Built-in default cannot be removed", "Không thể xóa lệnh mặc định"), Toast.LENGTH_SHORT).show();
                                }
                            })
                            .setNeutralButton(WhatsAppI18n.t("Close", "Đóng"), null)
                            .show();
                })
                .setPositiveButton(WhatsAppI18n.t("Add /Command", "Thêm lệnh"), (d, w) -> {
                    LinearLayout box = new LinearLayout(host);
                    box.setOrientation(LinearLayout.VERTICAL);
                    box.setPadding(dp(18), dp(10), dp(18), dp(8));
                    EditText triggerEt = new EditText(host);
                    triggerEt.setHint(WhatsAppI18n.t("Trigger (e.g. /meet)", "Lệnh tắt (vd: /meet)"));
                    triggerEt.setSingleLine(true);
                    box.addView(triggerEt);
                    EditText bodyEt = new EditText(host);
                    bodyEt.setHint(WhatsAppI18n.t("Reply text (supports {time}, {date})", "Nội dung (hỗ trợ {time}, {date})"));
                    bodyEt.setMinLines(2);
                    box.addView(bodyEt);
                    new AlertDialog.Builder(host)
                            .setTitle(WhatsAppI18n.t("New /Slash Template", "Thêm lệnh tắt mới"))
                            .setView(box)
                            .setPositiveButton(WhatsAppI18n.t("Save", "Lưu"), (sd, sw) -> {
                                if (WhatsAppWaveVHelpers.addSlashTemplate(
                                        triggerEt.getText().toString(), bodyEt.getText().toString())) {
                                    Toast.makeText(host, WhatsAppI18n.t("Template saved", "Đã lưu lệnh tắt"), Toast.LENGTH_SHORT).show();
                                    rebuildUi();
                                } else {
                                    Toast.makeText(host, WhatsAppI18n.t("Invalid trigger or empty text", "Lệnh tắt hoặc nội dung không hợp lệ"), Toast.LENGTH_SHORT).show();
                                }
                            })
                            .setNegativeButton(WhatsAppI18n.t("Cancel", "Hủy"), null)
                            .show();
                })
                .setNeutralButton(WhatsAppI18n.t("JSON I/O", "Xuất/Nhập JSON"), (d, w) -> {
                    String[] opts = {
                            WhatsAppI18n.t("Copy Templates JSON", "Sao chép JSON mẫu"),
                            WhatsAppI18n.t("Paste & Import JSON", "Dán & Nhập JSON")
                    };
                    new AlertDialog.Builder(host)
                            .setTitle(WhatsAppI18n.t("Slash Templates JSON Backup", "Sao lưu JSON lệnh tắt"))
                            .setItems(opts, (sd, which) -> {
                                if (which == 0) {
                                    WhatsAppRuntime.copySensitiveToClipboard(
                                            host, "WhatsApp X0R Slash Templates", WhatsAppWaveVHelpers.exportSlashTemplatesJson());
                                    Toast.makeText(host, WhatsAppI18n.t("Copied templates JSON", "Đã sao chép JSON lệnh tắt"), Toast.LENGTH_SHORT).show();
                                } else {
                                    EditText jsonEt = new EditText(host);
                                    jsonEt.setHint("{\"schema\":\"zaxor-whatsapp-templates-v1\",\"templates\":{...}}");
                                    jsonEt.setMinLines(4);
                                    new AlertDialog.Builder(host)
                                            .setTitle(WhatsAppI18n.t("Paste Templates JSON", "Dán JSON lệnh tắt"))
                                            .setView(jsonEt)
                                            .setPositiveButton(WhatsAppI18n.t("Import", "Nhập"), (idlg, iw) -> {
                                                boolean ok = WhatsAppWaveVHelpers.importSlashTemplatesJson(
                                                        jsonEt.getText() != null ? jsonEt.getText().toString() : "");
                                                Toast.makeText(host,
                                                        ok ? WhatsAppI18n.t("Templates imported", "Đã nhập lệnh tắt")
                                                                : WhatsAppI18n.t("Invalid templates JSON", "JSON lệnh tắt không hợp lệ"),
                                                        Toast.LENGTH_SHORT).show();
                                                if (ok) rebuildUi();
                                            })
                                            .setNegativeButton(WhatsAppI18n.t("Cancel", "Hủy"), null)
                                            .show();
                                }
                            })
                            .setNegativeButton(WhatsAppI18n.t("Close", "Đóng"), null)
                            .show();
                })
                .setNegativeButton(WhatsAppI18n.t("Close", "Đóng"), null)
                .show();
    }

    private void openProfilesModal() {
        String[] labels = {
                WhatsAppI18n.t("Ghost Mode (Hide Blue Ticks + Typing + Freeze Last Seen + Anti-Revoke)", "Chế độ Bóng ma (Ẩn tích xanh + Đang nhập + Đóng băng Online + Chống xóa)"),
                WhatsAppI18n.t("Clean Chat (Remove Meta AI + HD Media + Clean Links)", "Chat sạch (Ẩn Meta AI + Ảnh HD + Lọc link)"),
                WhatsAppI18n.t("Night OLED (AMOLED Black + Warm Dimmer + 120Hz)", "Đêm OLED (Đen thuần + Lọc mắt + 120Hz)")
        };
        AlertDialog.Builder b = new AlertDialog.Builder(host)
                .setTitle(WhatsAppI18n.t("Quick Profiles", "Hồ sơ nhanh"))
                .setItems(labels, (d, idx) -> {
                    String pid = idx == 0 ? "ghost_mode" : (idx == 1 ? "clean_chat" : "night_oled");
                    if (WhatsAppSettings.applyQuickProfile(pid)) {
                        rebuildUi();
                        WhatsAppRuntime.refreshActiveWindow();
                    }
                });
        if (WhatsAppSettings.hasProfileUndoSnapshot()) {
            b.setNeutralButton(WhatsAppI18n.t("Undo Last", "Hoàn tác"), (d, w) -> {
                WhatsAppSettings.undoLastQuickProfile();
                rebuildUi();
                WhatsAppRuntime.refreshActiveWindow();
            });
        }
        b.setNegativeButton(WhatsAppI18n.t("Close", "Đóng"), null).show();
    }

    private void openDimmerModal() {
        LinearLayout box = new LinearLayout(host);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(14), dp(20), dp(8));
        TextView lbl = new TextView(host);
        lbl.setText(WhatsAppI18n.t("Dimmer: ", "Giảm sáng: ") + WhatsAppSettings.getDimmerLevel() + "%");
        box.addView(lbl);
        SeekBar sb = new SeekBar(host);
        sb.setMax(65);
        sb.setProgress(WhatsAppSettings.getDimmerLevel());
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                WhatsAppSettings.setDimmerLevel(p);
                lbl.setText(WhatsAppI18n.t("Dimmer: ", "Giảm sáng: ") + p + "%");
                WhatsAppWindowController.applyNightDimmerToDialog(host, WhatsAppSettingsDialog.this);
                WhatsAppRuntime.refreshActiveWindow();
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        box.addView(sb);
        CheckBox warm = new CheckBox(host);
        warm.setText(WhatsAppI18n.t("Warm Amber Tint", "Tông ấm dịu mắt"));
        warm.setChecked(WhatsAppSettings.isDimmerWarm());
        warm.setOnCheckedChangeListener((cb, c) -> {
            WhatsAppSettings.setDimmerWarm(c);
            WhatsAppWindowController.applyNightDimmerToDialog(host, WhatsAppSettingsDialog.this);
            WhatsAppRuntime.refreshActiveWindow();
        });
        box.addView(warm);
        new AlertDialog.Builder(host).setTitle(WhatsAppI18n.t("OLED Dimmer", "Lọc dịu mắt OLED"))
                .setView(box).setPositiveButton(WhatsAppI18n.t("Done", "Xong"), (d, w) -> rebuildUi()).show();
    }

    private void openDiagnosticsModal() {
        String text = WhatsAppHooks.formatHitStats() + "\n\n--- LOGS ---\n" + WhatsAppLogger.dumpRedactedLogs();
        new AlertDialog.Builder(host)
                .setTitle(WhatsAppI18n.t("Hook Hits & Logs", "Thống kê Hook & Log"))
                .setMessage(text)
                .setPositiveButton(WhatsAppI18n.t("Copy", "Sao chép"), (d, w) -> WhatsAppRuntime.copySensitiveToClipboard(host, "WhatsApp X0R Diagnostics", text))
                .setNeutralButton(WhatsAppI18n.t("Clear", "Xóa"), (d, w) -> WhatsAppLogger.clearLogs())
                .setNegativeButton(WhatsAppI18n.t("Close", "Đóng"), null).show();
    }

    private void openCacheModal() {
        new AlertDialog.Builder(host)
                .setTitle(WhatsAppI18n.t("Safe Cache Cleaner", "Dọn bộ nhớ đệm an toàn"))
                .setMessage(WhatsAppI18n.t("Clears temp cache files without touching chats, media, or settings.", "Dọn tệp tạm an toàn, giữ nguyên tin nhắn, media và cài đặt."))
                .setPositiveButton(WhatsAppI18n.t("Clean Now", "Dọn ngay"), (d, w) -> {
                    long[] r = WhatsAppWindowController.clearAppCachesSafely(host);
                    String mb = String.format(Locale.US, "%.2f MB", r[0] / (1024.0 * 1024.0));
                    Toast.makeText(host, WhatsAppI18n.t("Freed " + mb, "Đã giải phóng " + mb), Toast.LENGTH_LONG).show();
                })
                .setNegativeButton(WhatsAppI18n.t("Cancel", "Hủy"), null).show();
    }

    private void openBackupModal() {
        String[] opts = {
                WhatsAppI18n.t("Export JSON (SAF)", "Xuất JSON (SAF)"),
                WhatsAppI18n.t("Import JSON (SAF)", "Nhập JSON (SAF)"),
                WhatsAppI18n.t("Copy JSON to Clipboard", "Sao chép JSON"),
                WhatsAppI18n.t("Reset Defaults", "Đặt lại mặc định")
        };
        new AlertDialog.Builder(host)
                .setTitle(WhatsAppI18n.t("JSON Settings Backup", "Sao lưu JSON"))
                .setItems(opts, (d, idx) -> {
                    if (idx == 0 && host instanceof WhatsAppSettingsActivity) ((WhatsAppSettingsActivity) host).launchSafExportJson();
                    else if (idx == 1 && host instanceof WhatsAppSettingsActivity) ((WhatsAppSettingsActivity) host).launchSafImportJson();
                    else if (idx == 2) WhatsAppRuntime.copySensitiveToClipboard(host, "WhatsApp X0R JSON", WhatsAppSettings.exportJson());
                    else if (idx == 3) { WhatsAppSettings.resetDefaults(); rebuildUi(); WhatsAppRuntime.refreshActiveWindow(); }
                })
                .setNegativeButton(WhatsAppI18n.t("Close", "Đóng"), null).show();
    }

    private LinearLayout makeCard(int strokeColor) {
        LinearLayout card = new LinearLayout(host);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(AuroraGraphics.makeGlassCard(host, aurora, false, false, strokeColor));
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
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
