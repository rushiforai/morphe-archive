/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerWave13Helpers.java
// Java / Android API 26+ / Clean-Room Wave G & Wave H (130 -> 148 Flagship Milestone)
package app.zaxor.extension.messenger;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Clean-room runtime engine for KazeXor Messenger Wave G (Branding &amp; Appearance)
 * and Wave H (Deep Privacy, Anti-Clutter &amp; Power Controls) — bringing KazeXor Messenger
 * to 148 curated non-root patches on Messenger 590.0.0.61.199.
 */
@SuppressWarnings("unused")
public final class MessengerWave13Helpers {
    public static final String DEFAULT_ACCENT_HEX = "#38BDF8";

    private static final Set<String> AD_ATTRIBUTION_PARAMS = new HashSet<>(Arrays.asList(
            "fbclid", "fb_action_ids", "fb_action_types", "fb_source", "fb_ref",
            "mibextid", "sfnsn", "rdid", "share_url", "ref", "refid",
            "__cft__[0]", "__tn__", "utm_source", "utm_medium", "utm_campaign",
            "utm_term", "utm_content", "igshid", "si"
    ));

    private static final String[][] ACCENT_PRESETS = new String[][]{
            {"Aurora Cyan", "#38BDF8"},
            {"Royal Violet", "#A78BFA"},
            {"Emerald Mint", "#34D399"},
            {"Crimson Rose", "#FB7185"},
            {"Amber Gold", "#FBBF24"},
            {"Sakura Pink", "#F472B6"},
            {"Electric Indigo", "#818CF8"},
            {"Platinum Silver", "#CBD5E1"}
    };

    /**
     * Live-switchable launcher aliases: Default + 5 KazeXor Original Adaptive Vector Icons +
     * 7 built-in Meta One launcher aliases inside Messenger AndroidManifest.xml.
     * Columns: {iconId, aliasClassName, viLabel, enLabel, previewHex}
     */
    public static final String[][] META_ONE_ICON_OPTIONS = new String[][]{
            {"default", "com.facebook.orca.auth.StartScreenActivity", "Mặc định (Messenger)", "Default (Messenger)", "#0084FF"},
            {"kazexor_aurora", "com.facebook.orca.LauncherAliasKazeXorAurora", "KazeXor Aurora Cyan (Adaptive)", "KazeXor Aurora Cyan (Adaptive)", "#38BDF8"},
            {"kazexor_amoled", "com.facebook.orca.LauncherAliasKazeXorAmoled", "KazeXor AMOLED Đen Tuyền", "KazeXor AMOLED Pure Black", "#111827"},
            {"kazexor_glass", "com.facebook.orca.LauncherAliasKazeXorGlass", "KazeXor Liquid Glass", "KazeXor Liquid Glass", "#3B82F6"},
            {"kazexor_violet", "com.facebook.orca.LauncherAliasKazeXorViolet", "KazeXor Royal Violet", "KazeXor Royal Violet", "#8B5CF6"},
            {"kazexor_stealth", "com.facebook.orca.LauncherAliasKazeXorStealth", "KazeXor Stealth Tối Giản", "KazeXor Stealth Minimal", "#71717A"},
            {"classic_blue", "com.facebook.orca.LauncherAliasClassicBlue", "Classic Blue (Xanh cổ điển)", "Classic Blue", "#0A66FF"},
            {"vaporwave", "com.facebook.orca.LauncherAliasVaporwave", "Vaporwave (Tím hồng Neon)", "Vaporwave", "#D946EF"},
            {"fab", "com.facebook.orca.LauncherAliasFab", "Fab (Rực rỡ)", "Fab", "#F97316"},
            {"chill", "com.facebook.orca.LauncherAliasChill", "Chill (Xanh ngọc dịu)", "Chill", "#06B6D4"},
            {"lovely", "com.facebook.orca.LauncherAliasLovely", "Lovely (Hồng ngọt ngào)", "Lovely", "#EC4899"},
            {"fierce", "com.facebook.orca.LauncherAliasFierce", "Fierce (Đỏ rực lửa)", "Fierce", "#EF4444"},
            {"dreamy", "com.facebook.orca.LauncherAliasDreamy", "Dreamy (Mộng mơ)", "Dreamy", "#8B5CF6"}
    };

    private MessengerWave13Helpers() {}

    // ── 1. Custom Accent Color Studio ───────────────────────────────────────

    public static int getCustomAccentColorInt() {
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_CUSTOM_ACCENT_COLOR)) {
            return Color.parseColor(DEFAULT_ACCENT_HEX);
        }
        return parseHexColorOrDefault(MessengerSettings.getWave13AccentHex(), Color.parseColor(DEFAULT_ACCENT_HEX));
    }

    public static int parseHexColorOrDefault(String hex, int fallback) {
        if (hex == null) return fallback;
        String clean = hex.trim();
        if (!clean.startsWith("#")) clean = "#" + clean;
        if (clean.length() != 7 && clean.length() != 9) return fallback;
        try {
            return Color.parseColor(clean);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    public static void showAccentColorGlassSheet(final Activity act) {
        if (act == null || act.isFinishing()) return;
        LinearLayout content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);

        final EditText hexInput = new EditText(act);
        hexInput.setText(MessengerSettings.getWave13AccentHex());
        hexInput.setHint("#38BDF8");
        hexInput.setTextColor(0xFFF8FAFC);
        hexInput.setHintTextColor(0xFF64748B);
        hexInput.setSingleLine(true);
        hexInput.setPadding(dp(act, 14), dp(act, 10), dp(act, 14), dp(act, 10));
        GradientDrawable etBg = new GradientDrawable();
        etBg.setColor(0x700F172A);
        etBg.setCornerRadius(dp(act, 14));
        etBg.setStroke(dp(act, 1), (getCustomAccentColorInt() & 0x00FFFFFF) | 0x88000000);
        hexInput.setBackground(etBg);
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        elp.bottomMargin = dp(act, 10);
        content.addView(hexInput, elp);

        final Dialog[] dlgRef = new Dialog[1];
        for (int i = 0; i < ACCENT_PRESETS.length; i += 2) {
            LinearLayout row = new LinearLayout(act);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = 0; j < 2 && (i + j) < ACCENT_PRESETS.length; j++) {
                final String name = ACCENT_PRESETS[i + j][0];
                final String hex = ACCENT_PRESETS[i + j][1];
                int col = Color.parseColor(hex);
                TextView chip = new TextView(act);
                chip.setText("● " + name);
                chip.setTextColor(0xFFF8FAFC);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                chip.setTypeface(Typeface.DEFAULT_BOLD);
                chip.setGravity(Gravity.CENTER);
                chip.setPadding(dp(act, 10), dp(act, 10), dp(act, 10), dp(act, 10));
                GradientDrawable cBg = new GradientDrawable();
                cBg.setColor((col & 0x00FFFFFF) | 0x33000000);
                cBg.setCornerRadius(dp(act, 14));
                cBg.setStroke(dp(act, 1), col);
                chip.setBackground(cBg);
                chip.setOnClickListener(v -> {
                    haptic(v);
                    hexInput.setText(hex);
                    MessengerSettings.setWave13AccentHex(hex);
                    Toast.makeText(act, MessengerI18n.t("🎨 Đã áp màu " + name + " (" + hex + ")",
                            "🎨 Applied " + name + " (" + hex + ")"), Toast.LENGTH_SHORT).show();
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                });
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (j == 0) clp.rightMargin = dp(act, 8);
                row.addView(chip, clp);
            }
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = dp(act, 8);
            content.addView(row, rlp);
        }

        content.addView(buildGlassActionCard(act,
                MessengerI18n.t("💾 Áp dụng mã màu Hex tùy chỉnh", "💾 Apply custom Hex color"),
                MessengerI18n.t("Đổi màu viền Kính Lỏng & nút bấm live tức thì", "Updates Liquid Glass accent live"),
                MessengerI18n.t("Áp dụng", "Apply"), true, getCustomAccentColorInt(), v -> {
                    String raw = hexInput.getText().toString().trim();
                    int parsed = parseHexColorOrDefault(raw, -1);
                    if (parsed == -1) {
                        Toast.makeText(act, MessengerI18n.t("❌ Mã màu không hợp lệ (VD: #38BDF8)", "❌ Invalid hex (e.g. #38BDF8)"),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    MessengerSettings.setWave13AccentHex(raw.startsWith("#") ? raw : ("#" + raw));
                    Toast.makeText(act, MessengerI18n.t("✅ Đã lưu màu chủ đạo!", "✅ Custom accent saved!"),
                            Toast.LENGTH_SHORT).show();
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                }));

        dlgRef[0] = showGlassSheet(act,
                MessengerI18n.t("🎨 Studio Màu Chủ Đạo Kính Lỏng", "🎨 Liquid Glass Accent Color Studio"),
                MessengerI18n.t("8 bảng màu sang xịn + hỗ trợ mã Hex #RRGGBB tùy ý",
                        "8 curated palettes + custom #RRGGBB hex support"),
                getCustomAccentColorInt(), content);
    }

    // ── 2. Incognito Keyboard (IME_FLAG_NO_PERSONALIZED_LEARNING) ───────────

    public static void applyIncognitoKeyboardIfEnabled(EditText editText) {
        if (editText == null) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_INCOGNITO_KEYBOARD)) return;
        try {
            int cur = editText.getImeOptions();
            if ((cur & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) == 0) {
                editText.setImeOptions(cur | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
            }
        } catch (Throwable ignored) {}
    }

    // ── 3. Keep Screen On & OLED Edge-to-Edge System Bars ───────────────────

    public static void onActivityWindowPolished(Activity act) {
        if (act == null || act.isFinishing()) return;
        Window w = act.getWindow();
        if (w == null) return;
        try {
            if (MessengerSettings.isActive(MessengerPatchFeature.X0R_KEEP_SCREEN_ON_IN_CHAT)) {
                w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
        } catch (Throwable ignored) {}

        try {
            if (MessengerSettings.isActive(MessengerPatchFeature.X0R_OLED_STATUS_NAV_BARS)) {
                w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                w.setStatusBarColor(Color.BLACK);
                w.setNavigationBarColor(Color.BLACK);
            }
        } catch (Throwable ignored) {}
    }

    // ── 4. Extended Ad-Attribution URL Stripper & Clean Copy Sanitizer ──────

    public static String stripAdAttributionParams(String url) {
        if (url == null || url.isEmpty() || !url.contains("?")) return url;
        try {
            int q = url.indexOf('?');
            String base = url.substring(0, q);
            String queryAndFrag = url.substring(q + 1);
            String frag = "";
            int hash = queryAndFrag.indexOf('#');
            if (hash >= 0) {
                frag = queryAndFrag.substring(hash);
                queryAndFrag = queryAndFrag.substring(0, hash);
            }
            StringBuilder kept = new StringBuilder();
            for (String part : queryAndFrag.split("&")) {
                if (part.isEmpty()) continue;
                int eq = part.indexOf('=');
                String key = (eq >= 0 ? part.substring(0, eq) : part).toLowerCase(Locale.US);
                if (AD_ATTRIBUTION_PARAMS.contains(key) || key.startsWith("utm_") || key.startsWith("__cft__")) {
                    continue;
                }
                if (kept.length() > 0) kept.append('&');
                kept.append(part);
            }
            if (kept.length() == 0) return base + frag;
            return base + "?" + kept + frag;
        } catch (Throwable ignored) {
            return url;
        }
    }

    /** Strips invisible zero-width tracking characters and trims excessive whitespace when copying text. */
    public static String sanitizeCopiedText(String raw) {
        if (raw == null) return "";
        String cleaned = raw.replace("\u200B", "")
                .replace("\u200C", "")
                .replace("\u200D", "")
                .replace("\uFEFF", "");
        if (cleaned.startsWith("http://") || cleaned.startsWith("https://")) {
            cleaned = stripAdAttributionParams(cleaned);
        }
        return cleaned.trim();
    }

    // ── 5. Granular Anti-Clutter & Media Flags ──────────────────────────────

    public static boolean shouldHideReelsBadge() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_REELS_TAB_BADGE);
    }

    public static boolean shouldUseCompactInboxDensity() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_COMPACT_INBOX_DENSITY);
    }

    public static boolean shouldMaskPrivacyAvatars() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_CHAT_AVATARS_PRIVACY);
    }

    public static boolean shouldHideActiveNowBar() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_ACTIVE_NOW_BAR);
    }

    public static boolean shouldHideChannelSuggestions() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_CHANNEL_SUGGESTIONS);
    }

    public static boolean shouldHideMarketplaceThreads() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_MARKETPLACE_THREADS);
    }

    public static boolean shouldDisableLinkPreviews() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_DISABLE_LINK_PREVIEWS);
    }

    public static boolean shouldDisableAutoPlayGifs() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_DISABLE_AUTO_PLAY_GIFS);
    }

    public static boolean shouldGuardAccidentalVoiceRecord() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_PREVENT_ACCIDENTAL_VOICE_RECORD);
    }

    // ── 6. Vault Retention Policy & Live Diagnostics Cockpit ────────────────

    public static int getVaultRetentionDays() {
        int d = MessengerSettings.getWave13VaultRetentionDays();
        return (d == 30 || d == 90 || d == 0) ? d : 0;
    }

    public static void showVaultRetentionGlassSheet(final Activity act) {
        if (act == null || act.isFinishing()) return;
        LinearLayout content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);
        final int cur = getVaultRetentionDays();
        final Dialog[] dlgRef = new Dialog[1];

        int[] days = new int[]{0, 30, 90};
        String[] titles = new String[]{
                MessengerI18n.t("♾️ Lưu vĩnh viễn (Không tự xóa)", "♾️ Keep forever (No auto-prune)"),
                MessengerI18n.t("🗓️ Tự dọn bản ghi cũ hơn 30 ngày", "🗓️ Auto-prune entries older than 30 days"),
                MessengerI18n.t("🗓️ Tự dọn bản ghi cũ hơn 90 ngày", "🗓️ Auto-prune entries older than 90 days")
        };
        for (int i = 0; i < days.length; i++) {
            final int d = days[i];
            content.addView(buildGlassActionCard(act, titles[i],
                    d == cur ? MessengerI18n.t("Đang áp dụng", "Currently active")
                            : MessengerI18n.t("Chạm để chọn", "Tap to select"),
                    d == cur ? "✓" : MessengerI18n.t("Chọn", "Set"),
                    d == cur, getCustomAccentColorInt(), v -> {
                        MessengerSettings.setWave13VaultRetentionDays(d);
                        Toast.makeText(act, MessengerI18n.t("✅ Đã cập nhật chính sách lưu Kho!", "✅ Retention updated!"),
                                Toast.LENGTH_SHORT).show();
                        if (dlgRef[0] != null) dlgRef[0].dismiss();
                    }));
        }

        dlgRef[0] = showGlassSheet(act,
                MessengerI18n.t("🗂️ Chính Sách Lưu Trữ Kho Thu Hồi", "🗂️ Vault Retention Policy"),
                MessengerI18n.t("Kiểm soát dung lượng Kho tin nhắn thu hồi gọn nhẹ lâu dài",
                        "Keep your local Recalled Vault lean and fast"),
                getCustomAccentColorInt(), content);
    }

    /** Generates a 100% offline, zero-PII diagnostic snapshot for troubleshooting. */
    public static String buildRedactedDiagnosticsReport() {
        Runtime rt = Runtime.getRuntime();
        long usedMb = Math.max(0L, (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L));
        long maxMb = Math.max(1L, rt.maxMemory() / (1024L * 1024L));
        int applied = MessengerSettings.getAppliedCount();
        int total = MessengerPatchFeature.values().length;
        int vaultCount = MessengerRecalledVaultStore.listEntries("", MessengerRecalledVaultStore.CAT_ALL).size();
        return "KazeXor Messenger X0R Diagnostics (Redacted · Zero PII)\n"
                + "• Patches Applied: " + applied + " / " + total + "\n"
                + "• Android API: " + Build.VERSION.SDK_INT + " (" + Build.VERSION.RELEASE + ")\n"
                + "• Heap Memory: " + usedMb + " MB / " + maxMb + " MB\n"
                + "• Recalled Vault Entries: " + vaultCount + "\n"
                + "• Accent Color: " + MessengerSettings.getWave13AccentHex() + "\n"
                + "• Incognito Keyboard: " + MessengerSettings.isActive(MessengerPatchFeature.X0R_INCOGNITO_KEYBOARD) + "\n"
                + "• Leak Guard: " + MessengerSettings.isActive(MessengerPatchFeature.X0R_SENSITIVE_LEAK_GUARD);
    }

    public static void showDiagnosticsCockpitGlassSheet(final Activity act) {
        if (act == null || act.isFinishing()) return;
        final String report = buildRedactedDiagnosticsReport();
        LinearLayout content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);

        TextView tv = new TextView(act);
        tv.setText(report);
        tv.setTextColor(0xFFE2E8F0);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.MONOSPACE);
        tv.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setColor(0x700F172A);
        boxBg.setCornerRadius(dp(act, 14));
        boxBg.setStroke(dp(act, 1), (getCustomAccentColorInt() & 0x00FFFFFF) | 0x66000000);
        tv.setBackground(boxBg);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.bottomMargin = dp(act, 12);
        content.addView(tv, tlp);

        final Dialog[] dlgRef = new Dialog[1];
        content.addView(buildGlassActionCard(act,
                MessengerI18n.t("📋 Sao chép báo cáo chẩn đoán (Đã ẩn PII)", "📋 Copy redacted diagnostics"),
                MessengerI18n.t("An toàn tuyệt đối · Không chứa token hay tin nhắn riêng",
                        "Zero tokens, zero personal data"),
                MessengerI18n.t("Chép", "Copy"), true, getCustomAccentColorInt(), v -> {
                    try {
                        ClipboardManager cm = (ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("X0R Diagnostics", report));
                        Toast.makeText(act, MessengerI18n.t("✅ Đã sao chép báo cáo chẩn đoán!", "✅ Diagnostics copied!"),
                                Toast.LENGTH_SHORT).show();
                    } catch (Throwable ignored) {}
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                }));

        dlgRef[0] = showGlassSheet(act,
                MessengerI18n.t("📊 Bảng Chẩn Đoán Hệ Thống X0R", "📊 X0R Live Diagnostics Cockpit"),
                MessengerI18n.t("Theo dõi sức khỏe bộ nhớ, số bản vá & lớp bảo vệ thời gian thực",
                        "Real-time patch health, heap telemetry & active privacy shields"),
                getCustomAccentColorInt(), content);
    }

    // ── Shared Aurora Liquid Glass Chrome ───────────────────────────────────

    public static Dialog showGlassSheetPublic(Activity act, String title, String subtitle, int accentColor, View body) {
        return showGlassSheet(act, title, subtitle, accentColor, body);
    }

    private static Dialog showGlassSheet(Activity act, String title, String subtitle, int accentColor, View body) {
        Dialog dlg = new Dialog(act);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dlg.setCancelable(true);

        LinearLayout card = new LinearLayout(act);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(act, 20), dp(act, 14), dp(act, 20), dp(act, 22));

        boolean gpuBlur = Build.VERSION.SDK_INT >= 31;
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(gpuBlur ? 0xB80B1020 : 0xF20B1020);
        bg.setCornerRadius(dp(act, 26));
        bg.setStroke(dp(act, 1), (accentColor & 0x00FFFFFF) | 0x77000000);
        card.setBackground(bg);

        View pill = new View(act);
        GradientDrawable pBg = new GradientDrawable();
        pBg.setColor(0x66CBD5E1);
        pBg.setCornerRadius(dp(act, 3));
        pill.setBackground(pBg);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(dp(act, 42), dp(act, 4));
        plp.gravity = Gravity.CENTER_HORIZONTAL;
        plp.bottomMargin = dp(act, 14);
        card.addView(pill, plp);

        TextView tvTitle = new TextView(act);
        tvTitle.setText(title);
        tvTitle.setTextColor(0xFFF8FAFC);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(tvTitle);

        TextView tvSub = new TextView(act);
        tvSub.setText(subtitle);
        tvSub.setTextColor(0xFF94A3B8);
        tvSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(act, 4);
        slp.bottomMargin = dp(act, 14);
        card.addView(tvSub, slp);

        card.addView(body);
        dlg.setContentView(card);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.BOTTOM);
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            lp.dimAmount = 0.42f;
            if (gpuBlur) applyGpuBlurApi31(w, lp);
            w.setAttributes(lp);
        }
        dlg.show();
        return dlg;
    }

    @TargetApi(31)
    private static void applyGpuBlurApi31(Window w, WindowManager.LayoutParams lp) {
        try {
            w.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
            lp.setBlurBehindRadius(36);
            w.setBackgroundBlurRadius(64);
        } catch (Throwable ignored) {}
    }

    private static View buildGlassActionCard(
            Activity act,
            String title,
            String desc,
            String cta,
            boolean primary,
            int accentColor,
            View.OnClickListener onClick
    ) {
        LinearLayout row = new LinearLayout(act);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(act, 16));
        if (primary) {
            bg.setColor((accentColor & 0x00FFFFFF) | 0x33000000);
            bg.setStroke(dp(act, 1), (accentColor & 0x00FFFFFF) | 0xAA000000);
        } else {
            bg.setColor(0x551E293B);
            bg.setStroke(dp(act, 1), 0x3394A3B8);
        }
        row.setBackground(bg);

        LinearLayout texts = new LinearLayout(act);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t1 = new TextView(act);
        t1.setText(title);
        t1.setTextColor(0xFFF8FAFC);
        t1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        t1.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(t1);

        TextView t2 = new TextView(act);
        t2.setText(desc);
        t2.setTextColor(0xFF94A3B8);
        t2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        texts.addView(t2);

        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.rightMargin = dp(act, 10);
        row.addView(texts, tlp);

        TextView pill = new TextView(act);
        pill.setText(cta);
        pill.setTextColor(primary ? 0xFF06101D : 0xFFE2E8F0);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setPadding(dp(act, 12), dp(act, 6), dp(act, 12), dp(act, 6));
        GradientDrawable pBg = new GradientDrawable();
        pBg.setColor(primary ? accentColor : 0x44334155);
        pBg.setCornerRadius(dp(act, 999));
        pill.setBackground(pBg);
        row.addView(pill);

        row.setOnClickListener(v -> {
            haptic(v);
            if (onClick != null) onClick.onClick(v);
        });

        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = dp(act, 9);
        row.setLayoutParams(rlp);
        return row;
    }

    private static void haptic(View v) {
        try { v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) {}
    }

    // ── 7. Meta One Custom App Icons Unlock & Live Switcher ────────────────

    public static boolean isMetaOneAppIconUnlockActive() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_META_ONE_APP_ICONS);
    }

    public static boolean shouldBypassCustomAppIconBenefit(String benefitName) {
        return "CUSTOM_APP_ICON".equals(benefitName) && isMetaOneAppIconUnlockActive();
    }

    public static boolean shouldForceEnableAppIconKillSwitch(String killSwitchName) {
        if (killSwitchName == null || !isMetaOneAppIconUnlockActive()) return false;
        return "com.facebook.messaging.appicon.plugins.AppiconKillSwitch".equals(killSwitchName)
                || "messaging.appicon.AppiconKillSwitch".equals(killSwitchName);
    }

    // ── 8. All Hidden & Meta One Features Unlocker ──────────────────────────

    private static final Set<String> HIDDEN_FEATURE_KILLSWITCHES = new HashSet<>(Arrays.asList(
            "com.facebook.messaging.accounttheme.plugins.settings.AccountthemeSettingsKillSwitch",
            "messaging.accounttheme.settings.AccountthemeSettingsKillSwitch",
            "com.facebook.messaging.apptheme.plugins.accentcolor.AppthemeAccentcolorKillSwitch",
            "messaging.apptheme.accentcolor.AppthemeAccentcolorKillSwitch",
            "com.facebook.messaging.earlyaccess.plugins.settings.EarlyaccessSettingsKillSwitch",
            "messaging.earlyaccess.settings.EarlyaccessSettingsKillSwitch",
            "com.facebook.messaging.msys.thread.customization.chatfont.plugins.MsysThreadCustomizationChatfontKillSwitch",
            "messaging.msys.thread.customization.chatfont.MsysThreadCustomizationChatfontKillSwitch",
            "com.facebook.messaging.quicksnap.plugins.QuicksnapKillSwitch",
            "messaging.quicksnap.QuicksnapKillSwitch",
            "com.facebook.messaging.cuckoo.plugins.CuckooKillSwitch",
            "messaging.cuckoo.CuckooKillSwitch",
            "com.facebook.messaging.cuckoo.thirdpartychats.plugins.ThirdPartyChatsKillSwitch",
            "messaging.cuckoo.thirdpartychats.ThirdPartyChatsKillSwitch",
            "com.facebook.messaging.reactions.plugins.customreactions.CustomReactionsKillSwitch",
            "messaging.reactions.customreactions.CustomReactionsKillSwitch",
            "com.facebook.messaging.threadlist.statuspog.plugins.metadataloader.ThreadlistStatuspogMetadataloaderKillSwitch",
            "messaging.threadlist.statuspog.metadataloader.ThreadlistStatuspogMetadataloaderKillSwitch",
            "com.facebook.messaging.userstatus.plugins.userstatus.UserStatusReplyKillSwitch",
            "messaging.userstatus.userstatus.UserStatusReplyKillSwitch"
    ));

    private static final String[][] HIDDEN_ACTIVITY_LAUNCHERS = new String[][]{
            {"📸 Mở Quicksnap (Chụp & Xem ảnh nhanh)", "🚀 Launch Quicksnap",
                    "com.facebook.messaging.quicksnap.QuicksnapActivity"},
            {"🎨 Branded Chat Themes (Meta One)", "🎨 Branded Chat Themes (Meta One)",
                    "com.facebook.messaging.accounttheme.deeplink.MessengerAccountThemePickerLauncherActivity"},
            {"🌈 App Theme & Accent Color gốc", "🌈 Native App Theme & Accent Color",
                    "com.facebook.messaging.apptheme.settingssurface.AppThemeSettingActivity"},
            {"🧪 Early Access (Tính năng thử nghiệm)", "🧪 Early Access Settings",
                    "com.facebook.messaging.earlyaccess.settingsui.EarlyAccessSettingActivity"},
            {"🛠️ Menu Nội Bộ Meta (Internal Prefs)", "🛠️ Meta Internal Preferences",
                    "com.facebook.messaging.internalprefs.MessengerInternalPreferenceActivity"},
            {"🗄️ MSYS Database Viewer (Nội bộ)", "🗄️ MSYS Database Viewer",
                    "com.facebook.messaging.internalprefs.dbviewer.MessengerMsysDBViewerActivity"}
    };

    public static boolean isHiddenFeaturesUnlockActive() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_UNLOCK_HIDDEN_FEATURES);
    }

    public static boolean shouldForceEnableHiddenKillSwitch(String killSwitchName) {
        if (killSwitchName == null) return false;
        if (shouldForceEnableAppIconKillSwitch(killSwitchName)) return true;
        return isHiddenFeaturesUnlockActive() && HIDDEN_FEATURE_KILLSWITCHES.contains(killSwitchName);
    }

    public static boolean shouldBypassHiddenBenefit(String benefitName) {
        if (benefitName == null) return false;
        if (shouldBypassCustomAppIconBenefit(benefitName)) return true;
        if (!isHiddenFeaturesUnlockActive()) return false;
        return "CUSTOM_APP_ICON".equals(benefitName)
                || benefitName.contains("STORY_CUSTOM_LIST")
                || benefitName.contains("STORY_PREVIEW")
                || benefitName.contains("STORY_VIEWER_LIST")
                || benefitName.contains("SUPER_REACTIONS")
                || benefitName.contains("CUSTOM_APP_THEME");
    }

    public static void showHiddenFeaturesStudioSheet(final Activity act) {
        if (act == null || act.isFinishing()) return;
        final int accent = getCustomAccentColorInt();
        ScrollView scroller = new ScrollView(act);
        LinearLayout content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);

        final Dialog[] dlgRef = new Dialog[1];
        for (final String[] item : HIDDEN_ACTIVITY_LAUNCHERS) {
            final String title = MessengerI18n.t(item[0], item[1]);
            final String clsName = item[2];
            content.addView(buildGlassActionCard(
                    act,
                    title,
                    clsName.substring(clsName.lastIndexOf('.') + 1),
                    MessengerI18n.t("Mở", "Open"),
                    false,
                    accent,
                    v -> {
                        try {
                            MessengerSettings.setFeatureEnabled(MessengerPatchFeature.X0R_UNLOCK_HIDDEN_FEATURES, true);
                            Intent intent = new Intent();
                            intent.setClassName(act.getPackageName(), clsName);
                            act.startActivity(intent);
                            if (dlgRef[0] != null) dlgRef[0].dismiss();
                        } catch (Throwable ignored) {
                            Toast.makeText(act,
                                    MessengerI18n.t("Không mở được màn hình này trực tiếp (có thể cần vào qua Cài đặt Messenger).",
                                            "Cannot open this screen directly (try from Messenger Settings)."),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }));
        }

        scroller.addView(content);
        scroller.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(act, 400)));
        dlgRef[0] = showGlassSheet(act,
                MessengerI18n.t("🔓 Tính Năng Ẩn & Công Cụ Nội Bộ", "🔓 Hidden Features & Internal Tools"),
                MessengerI18n.t("Mở nhanh các tính năng Beta, Meta One & Developer của Messenger 590",
                        "Quick-launch hidden Beta, Meta One & Developer screens"),
                accent, scroller);
    }

    // ── 9. Recalled Message Custom Colors & Animated Text Effects Studio ────

    private static final String[][] RECALLED_EFFECT_OPTIONS = new String[][]{
            {"none", "Tĩnh (Đơn sắc)", "Static (Solid)"},
            {"shimmer", "✨ Quét sáng Shimmer (Động)", "✨ Shimmer Wave (Animated)"},
            {"rainbow", "🌈 Cầu vồng 7 sắc (Động)", "🌈 Rainbow Flow (Animated)"},
            {"fire", "🔥 Lửa rực cháy (Động)", "🔥 Inferno Fire (Animated)"},
            {"ice", "❄️ Băng giá Neon (Động)", "❄️ Frost Ice (Animated)"},
            {"matrix", "💻 Matrix Cyber (Động)", "💻 Matrix Cyber (Animated)"},
            {"pulse", "💓 Nhịp thở Neon (Động)", "💓 Neon Pulse (Animated)"},
            {"glow", "💡 Phát sáng Neon Glow", "💡 Neon Glow"},
            {"glitch_shadow", "⚡ Bóng đổ Cyber 3D", "⚡ Cyber 3D Shadow"},
            {"gradient", "🎨 Dải màu Gradient", "🎨 Dual Gradient"},
            {"pill", "💊 Khung Pill bo tròn", "💊 Glowing Pill"}
    };

    private static final String[][] RECALLED_QUICK_PRESETS = new String[][]{
            {"Đỏ Cổ Điển", "#E11D48", "", "none", "bold"},
            {"Cyberpunk", "#EC4899", "#38BDF8", "glitch_shadow", "bold_italic"},
            {"Cầu Vồng", "#A855F7", "", "rainbow", "bold"},
            {"Lửa Rực", "#EF4444", "#FDE047", "fire", "bold"},
            {"Băng Giá", "#38BDF8", "#E0F2FE", "ice", "italic"},
            {"Matrix", "#22C55E", "#86EFAC", "matrix", "bold"}
    };

    private static final String[][] RECALLED_COLOR_PRESETS = new String[][]{
            {"Crimson", "#E11D48"},
            {"Neon Pink", "#EC4899"},
            {"Aurora Cyan", "#38BDF8"},
            {"Emerald", "#10B981"},
            {"Amber Gold", "#F59E0B"},
            {"Violet", "#A855F7"},
            {"Pure White", "#F8FAFC"},
            {"Coral Red", "#FB7185"}
    };

    public static void showRecalledStyleStudioSheet(final Activity act) {
        if (act == null || act.isFinishing()) return;
        final int accent = getCustomAccentColorInt();

        ScrollView scroller = new ScrollView(act);
        final LinearLayout root = new LinearLayout(act);
        root.setOrientation(LinearLayout.VERTICAL);

        // Live preview card
        final TextView previewTv = new TextView(act);
        previewTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        previewTv.setPadding(dp(act, 14), dp(act, 14), dp(act, 14), dp(act, 14));
        previewTv.setTextColor(0xFFF8FAFC);
        GradientDrawable prevBg = new GradientDrawable();
        prevBg.setColor(0x881E293B);
        prevBg.setCornerRadius(dp(act, 16));
        prevBg.setStroke(dp(act, 1), (accent & 0x00FFFFFF) | 0x66000000);
        previewTv.setBackground(prevBg);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.bottomMargin = dp(act, 12);
        root.addView(previewTv, plp);

        final EditText badgeHexEt = new EditText(act);
        badgeHexEt.setText(MessengerSettings.getRecalledBadgeHex());
        badgeHexEt.setHint("#E11D48");
        badgeHexEt.setTextColor(0xFFF8FAFC);
        badgeHexEt.setHintTextColor(0xFF64748B);
        badgeHexEt.setSingleLine(true);
        badgeHexEt.setPadding(dp(act, 12), dp(act, 9), dp(act, 12), dp(act, 9));
        GradientDrawable etBg = new GradientDrawable();
        etBg.setColor(0x700F172A);
        etBg.setCornerRadius(dp(act, 12));
        badgeHexEt.setBackground(etBg);

        final EditText bodyHexEt = new EditText(act);
        bodyHexEt.setText(MessengerSettings.getRecalledBodyHex());
        bodyHexEt.setHint(MessengerI18n.t("Để trống = giữ màu gốc (#RRGGBB)", "Blank = keep chat color (#RRGGBB)"));
        bodyHexEt.setTextColor(0xFFF8FAFC);
        bodyHexEt.setHintTextColor(0xFF64748B);
        bodyHexEt.setSingleLine(true);
        bodyHexEt.setPadding(dp(act, 12), dp(act, 9), dp(act, 12), dp(act, 9));
        bodyHexEt.setBackground(etBg);

        final EditText customLabelEt = new EditText(act);
        customLabelEt.setText(MessengerSettings.getRecalledCustomLabel());
        customLabelEt.setHint(MessengerI18n.t("Chữ nhãn tùy ý (VD: Bị xóa rồi nha 👀)", "Custom badge text (e.g. Unsent 👀)"));
        customLabelEt.setTextColor(0xFFF8FAFC);
        customLabelEt.setHintTextColor(0xFF64748B);
        customLabelEt.setSingleLine(true);
        customLabelEt.setPadding(dp(act, 12), dp(act, 9), dp(act, 12), dp(act, 9));
        customLabelEt.setBackground(etBg);

        final Runnable updatePreview = () -> previewTv.setText(
                MessengerRecalledMessageKeeper.buildBadgedText(
                        MessengerI18n.t("Tin nhắn mẫu đã được giữ lại từ Kho thu hồi ✨",
                                "Sample recalled message preserved in Aurora Vault ✨")));

        TextView lblPreset = new TextView(act);
        lblPreset.setText(MessengerI18n.t("⚡ Bộ Preset nhanh 1 chạm:", "⚡ 1-Tap Quick Presets:"));
        lblPreset.setTextColor(0xFFCBD5E1);
        lblPreset.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        lblPreset.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(lblPreset);

        for (int i = 0; i < RECALLED_QUICK_PRESETS.length; i += 3) {
            LinearLayout prow = new LinearLayout(act);
            prow.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = 0; j < 3 && (i + j) < RECALLED_QUICK_PRESETS.length; j++) {
                final String[] pr = RECALLED_QUICK_PRESETS[i + j];
                final int pc = parseHexColorOrDefault(pr[1], accent);
                TextView pchip = new TextView(act);
                pchip.setText(pr[0]);
                pchip.setTextColor(0xFFF8FAFC);
                pchip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                pchip.setTypeface(Typeface.DEFAULT_BOLD);
                pchip.setGravity(Gravity.CENTER);
                pchip.setPadding(dp(act, 6), dp(act, 8), dp(act, 6), dp(act, 8));
                GradientDrawable pbg = new GradientDrawable();
                pbg.setColor((pc & 0x00FFFFFF) | 0x44000000);
                pbg.setCornerRadius(dp(act, 12));
                pbg.setStroke(dp(act, 1), pc);
                pchip.setBackground(pbg);
                pchip.setOnClickListener(v -> {
                    haptic(v);
                    badgeHexEt.setText(pr[1]);
                    bodyHexEt.setText(pr[2]);
                    MessengerSettings.setRecalledBadgeHex(pr[1]);
                    MessengerSettings.setRecalledBodyHex(pr[2]);
                    MessengerSettings.setRecalledTextEffect(pr[3]);
                    MessengerSettings.setRecalledFontStyle(pr[4]);
                    updatePreview.run();
                });
                LinearLayout.LayoutParams pclp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                pclp.rightMargin = dp(act, 5);
                pclp.topMargin = dp(act, 4);
                pclp.bottomMargin = dp(act, 6);
                prow.addView(pchip, pclp);
            }
            root.addView(prow);
        }

        TextView lblCustomTxt = new TextView(act);
        lblCustomTxt.setText(MessengerI18n.t("0. Chữ nhãn tùy ý (để trống = Đã thu hồi):", "0. Custom badge text (blank = Recalled):"));
        lblCustomTxt.setTextColor(0xFFCBD5E1);
        lblCustomTxt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        lblCustomTxt.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(lblCustomTxt);
        LinearLayout.LayoutParams etLp0 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        etLp0.topMargin = dp(act, 4);
        etLp0.bottomMargin = dp(act, 8);
        root.addView(customLabelEt, etLp0);

        TextView lblBadge = new TextView(act);
        lblBadge.setText(MessengerI18n.t("1. Màu nhãn [Đã thu hồi] (Hex #RRGGBB):", "1. [Recalled] badge color (Hex #RRGGBB):"));
        lblBadge.setTextColor(0xFFCBD5E1);
        lblBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        lblBadge.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(lblBadge);
        LinearLayout.LayoutParams etLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        etLp.topMargin = dp(act, 4);
        etLp.bottomMargin = dp(act, 8);
        root.addView(badgeHexEt, etLp);

        for (int i = 0; i < RECALLED_COLOR_PRESETS.length; i += 4) {
            LinearLayout row = new LinearLayout(act);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = 0; j < 4 && (i + j) < RECALLED_COLOR_PRESETS.length; j++) {
                final String[] p = RECALLED_COLOR_PRESETS[i + j];
                final int c = parseHexColorOrDefault(p[1], accent);
                TextView chip = new TextView(act);
                chip.setText(p[0]);
                chip.setTextColor(0xFFF8FAFC);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                chip.setGravity(Gravity.CENTER);
                chip.setPadding(dp(act, 6), dp(act, 7), dp(act, 6), dp(act, 7));
                GradientDrawable cbg = new GradientDrawable();
                cbg.setColor((c & 0x00FFFFFF) | 0x33000000);
                cbg.setCornerRadius(dp(act, 10));
                cbg.setStroke(dp(act, 1), c);
                chip.setBackground(cbg);
                chip.setOnClickListener(v -> {
                    haptic(v);
                    badgeHexEt.setText(p[1]);
                    MessengerSettings.setRecalledBadgeHex(p[1]);
                    updatePreview.run();
                });
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                clp.rightMargin = dp(act, 5);
                clp.bottomMargin = dp(act, 6);
                row.addView(chip, clp);
            }
            root.addView(row);
        }

        TextView lblBody = new TextView(act);
        lblBody.setText(MessengerI18n.t("2. Màu chữ nội dung tin nhắn thu hồi:", "2. Recalled message text color:"));
        lblBody.setTextColor(0xFFCBD5E1);
        lblBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        lblBody.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(lblBody);
        root.addView(bodyHexEt, etLp);

        TextView lblStyle = new TextView(act);
        lblStyle.setText(MessengerI18n.t("3. Kiểu chữ, Cỡ nhãn & Gạch ngang:", "3. Font style, Scale & Decorations:"));
        lblStyle.setTextColor(0xFFCBD5E1);
        lblStyle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        lblStyle.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(lblStyle);

        LinearLayout fontRow = new LinearLayout(act);
        fontRow.setOrientation(LinearLayout.HORIZONTAL);
        final String[][] fontOpts = new String[][]{
                {"bold", "Đậm"}, {"italic", "Nghiêng"}, {"bold_italic", "Đậm+Ng"}, {"normal", "Thường"}
        };
        for (final String[] fo : fontOpts) {
            boolean actF = fo[0].equals(MessengerSettings.getRecalledFontStyle());
            TextView fc = new TextView(act);
            fc.setText(fo[1]);
            fc.setTextColor(actF ? 0xFF06101D : 0xFFE2E8F0);
            fc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            fc.setTypeface(Typeface.DEFAULT_BOLD);
            fc.setGravity(Gravity.CENTER);
            fc.setPadding(dp(act, 6), dp(act, 7), dp(act, 6), dp(act, 7));
            GradientDrawable fbg = new GradientDrawable();
            fbg.setColor(actF ? accent : 0x44334155);
            fbg.setCornerRadius(dp(act, 10));
            fc.setBackground(fbg);
            fc.setOnClickListener(v -> {
                haptic(v);
                MessengerSettings.setRecalledFontStyle(fo[0]);
                updatePreview.run();
            });
            LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            flp.rightMargin = dp(act, 5);
            flp.topMargin = dp(act, 4);
            flp.bottomMargin = dp(act, 6);
            fontRow.addView(fc, flp);
        }
        root.addView(fontRow);

        LinearLayout scaleRow = new LinearLayout(act);
        scaleRow.setOrientation(LinearLayout.HORIZONTAL);
        for (final int pct : new int[]{72, 82, 95, 108}) {
            boolean actS = pct == MessengerSettings.getRecalledBadgeScalePercent();
            TextView sc = new TextView(act);
            sc.setText(pct + "%");
            sc.setTextColor(actS ? 0xFF06101D : 0xFFE2E8F0);
            sc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            sc.setTypeface(Typeface.DEFAULT_BOLD);
            sc.setGravity(Gravity.CENTER);
            sc.setPadding(dp(act, 6), dp(act, 7), dp(act, 6), dp(act, 7));
            GradientDrawable sbg = new GradientDrawable();
            sbg.setColor(actS ? accent : 0x44334155);
            sbg.setCornerRadius(dp(act, 10));
            sc.setBackground(sbg);
            sc.setOnClickListener(v -> {
                haptic(v);
                MessengerSettings.setRecalledBadgeScalePercent(pct);
                updatePreview.run();
            });
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            slp.rightMargin = dp(act, 5);
            slp.bottomMargin = dp(act, 8);
            scaleRow.addView(sc, slp);
        }
        root.addView(scaleRow);

        LinearLayout decoRow = new LinearLayout(act);
        decoRow.setOrientation(LinearLayout.HORIZONTAL);
        final TextView strikeBtn = new TextView(act);
        strikeBtn.setText(MessengerI18n.t(
                (MessengerSettings.isRecalledStrikeBodyEnabled() ? "✅ " : "") + "Gạch ngang tin",
                (MessengerSettings.isRecalledStrikeBodyEnabled() ? "✅ " : "") + "Strikethrough"));
        strikeBtn.setTextColor(0xFFF8FAFC);
        strikeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        strikeBtn.setGravity(Gravity.CENTER);
        strikeBtn.setPadding(dp(act, 8), dp(act, 8), dp(act, 8), dp(act, 8));
        GradientDrawable stBg = new GradientDrawable();
        stBg.setColor(0x551E293B);
        stBg.setCornerRadius(dp(act, 10));
        strikeBtn.setBackground(stBg);
        strikeBtn.setOnClickListener(v -> {
            haptic(v);
            boolean next = !MessengerSettings.isRecalledStrikeBodyEnabled();
            MessengerSettings.setRecalledStrikeBodyEnabled(next);
            strikeBtn.setText((next ? "✅ " : "") + MessengerI18n.t("Gạch ngang tin", "Strikethrough"));
            updatePreview.run();
        });
        LinearLayout.LayoutParams dlp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        dlp1.rightMargin = dp(act, 6);
        dlp1.bottomMargin = dp(act, 8);
        decoRow.addView(strikeBtn, dlp1);

        final TextView underBtn = new TextView(act);
        underBtn.setText(MessengerI18n.t(
                (MessengerSettings.isRecalledUnderlineBadgeEnabled() ? "✅ " : "") + "Gạch chân nhãn",
                (MessengerSettings.isRecalledUnderlineBadgeEnabled() ? "✅ " : "") + "Underline badge"));
        underBtn.setTextColor(0xFFF8FAFC);
        underBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        underBtn.setGravity(Gravity.CENTER);
        underBtn.setPadding(dp(act, 8), dp(act, 8), dp(act, 8), dp(act, 8));
        underBtn.setBackground(stBg);
        underBtn.setOnClickListener(v -> {
            haptic(v);
            boolean next = !MessengerSettings.isRecalledUnderlineBadgeEnabled();
            MessengerSettings.setRecalledUnderlineBadgeEnabled(next);
            underBtn.setText((next ? "✅ " : "") + MessengerI18n.t("Gạch chân nhãn", "Underline badge"));
            updatePreview.run();
        });
        LinearLayout.LayoutParams dlp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        dlp2.bottomMargin = dp(act, 8);
        decoRow.addView(underBtn, dlp2);
        root.addView(decoRow);

        TextView lblEff = new TextView(act);
        lblEff.setText(MessengerI18n.t("4. Hiệu ứng chữ thu hồi (11 kiểu):", "4. Recalled text effect (11 styles):"));
        lblEff.setTextColor(0xFFCBD5E1);
        lblEff.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        lblEff.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lelp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lelp.topMargin = dp(act, 4);
        lelp.bottomMargin = dp(act, 6);
        root.addView(lblEff, lelp);

        final Dialog[] dlgRef = new Dialog[1];
        final Runnable[] refreshEffectsRef = new Runnable[1];
        final LinearLayout effBox = new LinearLayout(act);
        effBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(effBox);

        refreshEffectsRef[0] = () -> {
            effBox.removeAllViews();
            String curEff = MessengerSettings.getRecalledTextEffect();
            for (final String[] opt : RECALLED_EFFECT_OPTIONS) {
                final boolean active = opt[0].equals(curEff);
                effBox.addView(buildGlassActionCard(
                        act,
                        (active ? "✅ " : "") + MessengerI18n.t(opt[1], opt[2]),
                        opt[0],
                        active ? MessengerI18n.t("Đang dùng", "Active") : MessengerI18n.t("Chọn", "Select"),
                        active,
                        accent,
                        v -> {
                            MessengerSettings.setRecalledCustomLabel(customLabelEt.getText().toString().trim());
                            MessengerSettings.setRecalledBadgeHex(badgeHexEt.getText().toString().trim());
                            MessengerSettings.setRecalledBodyHex(bodyHexEt.getText().toString().trim());
                            MessengerSettings.setRecalledTextEffect(opt[0]);
                            updatePreview.run();
                            refreshEffectsRef[0].run();
                        }));
            }
        };

        root.addView(buildGlassActionCard(
                act,
                MessengerI18n.t("💾 Lưu toàn bộ Tùy Chỉnh & Áp Dụng", "💾 Save All Customizations & Apply"),
                MessengerI18n.t("Áp dụng cho cả đoạn chat & danh sách hộp thư", "Applies to chat bubbles & inbox snippets"),
                MessengerI18n.t("Áp dụng", "Apply"),
                true,
                accent,
                v -> {
                    MessengerSettings.setRecalledCustomLabel(customLabelEt.getText().toString().trim());
                    MessengerSettings.setRecalledBadgeHex(badgeHexEt.getText().toString().trim());
                    MessengerSettings.setRecalledBodyHex(bodyHexEt.getText().toString().trim());
                    updatePreview.run();
                    Toast.makeText(act,
                            MessengerI18n.t("Đã lưu kiểu chữ & màu chống thu hồi!", "Saved recalled text color & animation!"),
                            Toast.LENGTH_SHORT).show();
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                }));

        updatePreview.run();
        refreshEffectsRef[0].run();

        scroller.addView(root);
        scroller.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(act, 440)));

        dlgRef[0] = showGlassSheet(act,
                MessengerI18n.t("🎨 Studio Chống Thu Hồi (Màu & Hiệu Ứng)", "🎨 Anti-Recall Style & Animation Studio"),
                MessengerI18n.t("Tùy chỉnh màu sắc và hiệu ứng chữ động cho tin nhắn thu hồi",
                        "Customize colors and animated text effects for recalled messages"),
                accent, scroller);

        // Drive 30fps live preview inside the sheet while dialog is showing
        final android.os.Handler animHandler = new android.os.Handler(android.os.Looper.getMainLooper());
        final Runnable ticker = new Runnable() {
            @Override
            public void run() {
                if (dlgRef[0] != null && dlgRef[0].isShowing()) {
                    String eff = MessengerSettings.getRecalledTextEffect();
                    if ("shimmer".equals(eff) || "rainbow".equals(eff) || "pulse".equals(eff)
                            || "fire".equals(eff) || "ice".equals(eff) || "matrix".equals(eff)) {
                        previewTv.invalidate();
                    }
                    animHandler.postDelayed(this, 33L);
                }
            }
        };
        animHandler.postDelayed(ticker, 33L);
    }

    public static String getCurrentLauncherIconId(Context ctx) {
        if (ctx != null) {
            try {
                PackageManager pm = ctx.getPackageManager();
                String pkg = ctx.getPackageName();
                for (String[] opt : META_ONE_ICON_OPTIONS) {
                    if ("default".equals(opt[0])) continue;
                    int state = pm.getComponentEnabledSetting(new ComponentName(pkg, opt[1]));
                    if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                        return opt[0];
                    }
                }
                int defState = pm.getComponentEnabledSetting(new ComponentName(pkg, META_ONE_ICON_OPTIONS[0][1]));
                if (defState == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                        || defState == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT) {
                    return "default";
                }
            } catch (Throwable ignored) {}
        }
        return MessengerSettings.getMetaOneSelectedIconId();
    }

    public static String getCurrentLauncherIconLabel(Context ctx) {
        String id = getCurrentLauncherIconId(ctx);
        for (String[] opt : META_ONE_ICON_OPTIONS) {
            if (opt[0].equals(id)) {
                return MessengerI18n.t(opt[2], opt[3]);
            }
        }
        return MessengerI18n.t(META_ONE_ICON_OPTIONS[0][2], META_ONE_ICON_OPTIONS[0][3]);
    }

    public static boolean applyMetaOneLauncherIcon(Context ctx, String targetIconId) {
        if (ctx == null || targetIconId == null) return false;
        String chosenAlias = null;
        for (String[] opt : META_ONE_ICON_OPTIONS) {
            if (opt[0].equals(targetIconId)) {
                chosenAlias = opt[1];
                break;
            }
        }
        if (chosenAlias == null) return false;

        try {
            MessengerSettings.setFeatureEnabled(MessengerPatchFeature.X0R_META_ONE_APP_ICONS, true);
            PackageManager pm = ctx.getPackageManager();
            String pkg = ctx.getPackageName();
            // Enable the target alias first so Android launcher never loses the app entry mid-transition
            pm.setComponentEnabledSetting(
                    new ComponentName(pkg, chosenAlias),
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP);
            for (String[] opt : META_ONE_ICON_OPTIONS) {
                if (opt[0].equals(targetIconId)) continue;
                try {
                    pm.setComponentEnabledSetting(
                            new ComponentName(pkg, opt[1]),
                            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                            PackageManager.DONT_KILL_APP);
                } catch (Throwable ignored) {}
            }
            MessengerSettings.setMetaOneSelectedIconId(targetIconId);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Self-heals duplicate launcher icons on cold start (e.g., if Meta's AppComponentManager
     * or an older build enabled multiple aliases), ensuring exactly one launcher entry is active.
     */
    public static void enforceSingleActiveLauncherIcon(Context ctx) {
        if (ctx == null) return;
        try {
            PackageManager pm = ctx.getPackageManager();
            String pkg = ctx.getPackageName();
            int enabledCount = 0;
            for (String[] opt : META_ONE_ICON_OPTIONS) {
                try {
                    int st = pm.getComponentEnabledSetting(new ComponentName(pkg, opt[1]));
                    boolean isDefaultAlias = "default".equals(opt[0]);
                    boolean active = (st == PackageManager.COMPONENT_ENABLED_STATE_ENABLED)
                            || (isDefaultAlias && st == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT);
                    if (active) enabledCount++;
                } catch (Throwable ignored) {}
            }
            if (enabledCount <= 1) return;

            String desired = MessengerSettings.getMetaOneSelectedIconId();
            if (desired == null || desired.isEmpty()) desired = "default";
            String chosenAlias = META_ONE_ICON_OPTIONS[0][1];
            for (String[] opt : META_ONE_ICON_OPTIONS) {
                if (opt[0].equals(desired)) {
                    chosenAlias = opt[1];
                    break;
                }
            }
            pm.setComponentEnabledSetting(
                    new ComponentName(pkg, chosenAlias),
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP);
            for (String[] opt : META_ONE_ICON_OPTIONS) {
                if (opt[1].equals(chosenAlias)) continue;
                try {
                    pm.setComponentEnabledSetting(
                            new ComponentName(pkg, opt[1]),
                            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                            PackageManager.DONT_KILL_APP);
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
    }

    public static void openNativeMetaAppIconPicker(Activity act) {
        if (act == null || act.isFinishing()) return;
        try {
            MessengerSettings.setFeatureEnabled(MessengerPatchFeature.X0R_META_ONE_APP_ICONS, true);
            Intent intent = new Intent();
            intent.setClassName(act.getPackageName(), "com.facebook.messaging.appicon.deeplink.ChangeAppIconDeeplinkActivity");
            act.startActivity(intent);
        } catch (Throwable ignored) {
            Toast.makeText(act,
                    MessengerI18n.t("Không mở được giao diện gốc của Meta trên phiên bản này.",
                            "Unable to launch Meta's native icon picker on this build."),
                    Toast.LENGTH_SHORT).show();
        }
    }

    public static void showMetaOneAppIconSheet(final Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        final MessengerSettingsUi ui = new MessengerSettingsUi(act, MessengerSettings.resolveUiLight(act));
        final int accent = getCustomAccentColorInt();
        final String currentId = getCurrentLauncherIconId(act);

        ScrollView scroller = new ScrollView(act);
        scroller.setVerticalScrollBarEnabled(false);
        LinearLayout content = ui.column();
        scroller.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final Dialog[] dlgRef = new Dialog[1];
        boolean addedKazeXorHeader = false;
        boolean addedMetaHeader = false;

        for (final String[] opt : META_ONE_ICON_OPTIONS) {
            final String iconId = opt[0];
            boolean isKazeXor = iconId.startsWith("kazexor_");
            if (isKazeXor && !addedKazeXorHeader) {
                addedKazeXorHeader = true;
                ui.add(content, ui.text(MessengerI18n.t("✦ Bộ 5 biểu tượng KazeXor Adaptive Vector độc quyền",
                        "✦ 5 KazeXor Original Adaptive Vector Icons"), 12.5f, ui.accent, true), 10);
            } else if (!isKazeXor && !"default".equals(iconId) && !addedMetaHeader) {
                addedMetaHeader = true;
                ui.add(content, ui.text(MessengerI18n.t("◆ Bộ 7 biểu tượng Meta One gốc",
                        "◆ 7 Built-in Meta One Icons"), 12.5f, ui.muted, true), 12);
            }

            final String label = MessengerI18n.t(opt[2], opt[3]);
            final boolean isActive = iconId.equals(currentId);
            final int badgeColor = parseHexColorOrDefault(opt[4], accent);

            LinearLayout card = ui.row();
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(ui.dp(12), ui.dp(10), ui.dp(12), ui.dp(10));
            card.setBackground(isActive
                    ? ui.shape(MessengerSettingsUi.withAlpha(badgeColor, ui.light ? 0x1A : 0x2C), badgeColor, 16)
                    : ui.shape(ui.surfaceElevated, ui.rimBorder, 16));
            card.setClickable(true);
            card.setFocusable(true);
            MessengerSettingsUi.attachPressSpring(card);

            FrameLayout swatch = new FrameLayout(act);
            swatch.setBackground(ui.shape(badgeColor, MessengerSettingsUi.withAlpha(0xFFFFFFFF, 0x55), 14));
            TextView glyph = ui.text(isKazeXor ? "⚡" : ("default".equals(iconId) ? "M" : "◆"), 15f, 0xFFFFFFFF, true);
            glyph.setGravity(Gravity.CENTER);
            swatch.addView(glyph, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(ui.dp(38), ui.dp(38));
            swLp.setMarginEnd(ui.dp(12));
            card.addView(swatch, swLp);

            LinearLayout infoCol = ui.column();
            ui.add(infoCol, ui.text((isActive ? "✅ " : "") + label, 14f, ui.text, true), 0);
            ui.add(infoCol, ui.text(opt[1].replace("com.facebook.orca.", ""), 11.5f, ui.muted, false), 2);
            card.addView(infoCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            Button pickBtn = ui.pillChip(
                    isActive ? MessengerI18n.t("Đang dùng", "Active") : MessengerI18n.t("Chọn", "Apply"),
                    isActive);
            View.OnClickListener applyClick = v -> {
                boolean ok = applyMetaOneLauncherIcon(act, iconId);
                if (ok) {
                    Toast.makeText(act,
                            MessengerI18n.t("Đã đổi icon thành: " + label + " (Launcher sẽ cập nhật sau vài giây)",
                                    "Switched icon to: " + label + " (Launcher updates in a few seconds)"),
                            Toast.LENGTH_LONG).show();
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                } else {
                    Toast.makeText(act,
                            MessengerI18n.t("Không thể đổi icon trên thiết bị này.",
                                    "Unable to switch launcher icon on this device."),
                            Toast.LENGTH_SHORT).show();
                }
            };
            card.setOnClickListener(applyClick);
            pickBtn.setOnClickListener(applyClick);
            card.addView(pickBtn);
            ui.add(content, card, 7);
        }

        Button nativeBtn = ui.tonalButton(MessengerI18n.t(
                "🔗 Mở giao diện chọn Icon gốc của Meta",
                "🔗 Open Meta Native App Icon Picker"));
        nativeBtn.setOnClickListener(v -> {
            if (dlgRef[0] != null) dlgRef[0].dismiss();
            openNativeMetaAppIconPicker(act);
        });
        ui.add(content, nativeBtn, 12);

        dlgRef[0] = MessengerSettingsDialog.showAuroraSheetDialog(
                act, ui,
                MessengerI18n.t("✨ Studio Biểu Tượng KazeXor & Meta One", "✨ KazeXor & Meta One Icon Studio"),
                MessengerI18n.t("13 biểu tượng đổi trực tiếp (hỗ trợ Adaptive & Material You)",
                        "13 live-switchable launcher icons (Adaptive & Material You)"),
                scroller,
                null, null,
                MessengerI18n.t("Đóng", "Close"));
    }

    private static int dp(Context ctx, int v) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics());
    }
}
