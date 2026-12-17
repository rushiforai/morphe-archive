/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerWave10Helpers.java
// Java / Android API 26+ / Clean-Room Wave D 9-Feature Flagship Engine (Liquid Glass)
package app.zaxor.extension.messenger;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.File;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.WeakHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Clean-room runtime engine for KazeXor Messenger Wave D (Final 9 Flagship Features):
 * <ol>
 *   <li>Send Any File Attachment Bridge (ACTION_OPEN_DOCUMENT / universal file share)</li>
 *   <li>Quick Macros &amp; Slash Commands (/stk, /dc, /calc 250000*4 + Liquid Glass sheet)</li>
 *   <li>Free Voice Playback Speed Studio (0.75x – 3.0x via MediaPlayer.setPlaybackParams)</li>
 *   <li>Privacy Anti-Peep Blur Mode (1-tap RenderEffect/frosted shield over chat/inbox)</li>
 *   <li>Per-Chat Custom Wallpaper (image path + configurable dim overlay per threadKey)</li>
 *   <li>Avatar HD Zoom &amp; Saver (Liquid Glass full-res avatar preview + download)</li>
 *   <li>Custom Double-Tap Gesture (disable accidental heart, or map to copy/translate)</li>
 *   <li>1-Tap Smart Cache Cleaner (reclaims Messenger media cache while 100% preserving login &amp; X0R Vault)</li>
 * </ol>
 * 100% Non-Root, Android API 26 compile-clean, zero hardcoded obfuscated DEX symbols.
 */
@SuppressWarnings("unused")
public final class MessengerWave10Helpers {
    public static final String DOUBLE_TAP_STOCK = "stock";
    public static final String DOUBLE_TAP_DISABLE = "disable";
    public static final String DOUBLE_TAP_COPY = "copy";
    public static final String DOUBLE_TAP_TRANSLATE = "translate";

    private static final String PRIVACY_SHIELD_TAG = "zaxor_privacy_anti_peep_shield";
    private static final String WALLPAPER_TAG = "zaxor_custom_chat_wallpaper";
    private static final String MACRO_WATCHER_TAG = "zaxor_macro_watcher_attached";

    private static final float[] VOICE_SPEEDS = new float[]{0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 2.5f, 3.0f};
    private static final List<String> SAFE_CACHE_DIRS = Arrays.asList(
            "image_scoped", "fb_temp", "fb_temp_scoped", "fb_trash_manager",
            "exo_cache", "video_cache", "fresco", "image_cache", "download_response"
    );

    private static final ExecutorService IO_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-wave10-io");
        t.setDaemon(true);
        return t;
    });

    private static volatile Map<String, String> cachedMacros;
    private static volatile Map<String, String> cachedWallpapers;
    private static volatile float cachedVoiceSpeed = -1f;
    private static volatile String cachedDoubleTapMode = null;
    private static volatile boolean privacyPeekTemporaryOff = false;

    private MessengerWave10Helpers() {}

    // ── 1. Send Any File Attachment Bridge ──────────────────────────────────

    public static void launchAnyFilePicker(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_SEND_ANY_FILE)) {
            Toast.makeText(activity, MessengerI18n.t(
                    "Hãy bật tính năng Gửi mọi định dạng file (X0R) trong Cài đặt trước.",
                    "Enable X0R Send Any File in Settings first."), Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pick.addCategory(Intent.CATEGORY_OPENABLE);
            pick.setType("*/*");
            pick.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
            activity.startActivity(Intent.createChooser(pick, MessengerI18n.t(
                    "📎 Chọn tệp bất kỳ để gửi qua Messenger (X0R)",
                    "📎 Pick any file to send via Messenger (X0R)")));
        } catch (Throwable t) {
            MessengerLogger.w("launchAnyFilePicker failed: " + t.getMessage());
            Toast.makeText(activity, MessengerI18n.t(
                    "Không mở được trình chọn tệp hệ thống.",
                    "Could not open system document picker."), Toast.LENGTH_SHORT).show();
        }
    }

    // ── 2. Quick Macros & Slash Commands (/stk, /dc, /calc) ─────────────────

    public static Map<String, String> getMacros() {
        Map<String, String> cached = cachedMacros;
        if (cached != null) return cached;
        Map<String, String> map = parseStringMapJson(MessengerSettings.getWave10MacrosJson());
        if (map.isEmpty()) {
            map = new LinkedHashMap<>();
            map.put("/ok", MessengerI18n.t("Ok bạn nhé, mình đã nhận được!", "Got it, thanks!"));
            map.put("/stk", MessengerI18n.t("STK: (Chỉnh sửa trong X0R Quick Macros)", "Bank Account: (Edit in X0R Quick Macros)"));
            map.put("/dc", MessengerI18n.t("Địa chỉ: (Chỉnh sửa trong X0R Quick Macros)", "Address: (Edit in X0R Quick Macros)"));
        }
        cachedMacros = Collections.unmodifiableMap(map);
        return cachedMacros;
    }

    public static void putMacro(String trigger, String expansion) {
        if (trigger == null || trigger.trim().isEmpty() || expansion == null || expansion.trim().isEmpty()) return;
        String key = trigger.trim().toLowerCase(Locale.ROOT);
        if (!key.startsWith("/")) key = "/" + key;
        Map<String, String> next = new LinkedHashMap<>(getMacros());
        if (next.size() >= 50 && !next.containsKey(key)) return;
        next.put(key, expansion.trim());
        cachedMacros = Collections.unmodifiableMap(next);
        MessengerSettings.setWave10MacrosJson(encodeStringMapJson(next));
    }

    public static void removeMacro(String trigger) {
        if (trigger == null || trigger.trim().isEmpty()) return;
        String key = trigger.trim().toLowerCase(Locale.ROOT);
        Map<String, String> next = new LinkedHashMap<>(getMacros());
        next.remove(key);
        cachedMacros = Collections.unmodifiableMap(next);
        MessengerSettings.setWave10MacrosJson(encodeStringMapJson(next));
    }

    private static final Map<EditText, Boolean> ATTACHED_MACRO_WATCHERS =
            Collections.synchronizedMap(new WeakHashMap<>());

    /**
     * Evaluates a slash command or quick macro trigger (e.g. {@code /stk}, {@code /calc 250000*4},
     * {@code /time}, {@code /date}, {@code /now}).
     * Returns the expanded text if matched, or {@code null} if not a macro/command.
     */
    public static String expandSlashCommand(String input) {
        if (input == null) return null;
        String trimmed = input.trim();
        if (!trimmed.startsWith("/") || trimmed.length() < 2) return null;
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.startsWith("/calc ")) {
            String expr = trimmed.substring(6).trim();
            Double res = evaluateSimpleArithmetic(expr);
            if (res != null && Double.isFinite(res)) {
                DecimalFormat df = new DecimalFormat("#,###.####");
                return expr + " = " + df.format(res);
            }
            return null;
        }
        if ("/time".equals(lower)) {
            return new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        }
        if ("/date".equals(lower)) {
            return new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        }
        if ("/now".equals(lower)) {
            return new SimpleDateFormat("HH:mm · dd/MM/yyyy", Locale.getDefault()).format(new Date());
        }
        return getMacros().get(lower);
    }

    /** Safe zero-dependency arithmetic evaluator supporting +, -, *, / (no eval/script injection). */
    static Double evaluateSimpleArithmetic(String expr) {
        if (expr == null || expr.trim().isEmpty() || expr.length() > 64) return null;
        String s = expr.replaceAll("\\s+", "");
        try {
            // Find last + or - outside leading sign
            for (int i = s.length() - 1; i > 0; i--) {
                char c = s.charAt(i);
                if (c == '+' || c == '-') {
                    char prev = s.charAt(i - 1);
                    if (prev != '+' && prev != '-' && prev != '*' && prev != '/') {
                        Double l = evaluateSimpleArithmetic(s.substring(0, i));
                        Double r = evaluateSimpleArithmetic(s.substring(i + 1));
                        if (l == null || r == null) return null;
                        return c == '+' ? l + r : l - r;
                    }
                }
            }
            for (int i = s.length() - 1; i > 0; i--) {
                char c = s.charAt(i);
                if (c == '*' || c == '/') {
                    Double l = evaluateSimpleArithmetic(s.substring(0, i));
                    Double r = evaluateSimpleArithmetic(s.substring(i + 1));
                    if (l == null || r == null) return null;
                    if (c == '/' && Math.abs(r) < 1e-12) return null;
                    return c == '*' ? l * r : l / r;
                }
            }
            return Double.parseDouble(s);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Attaches a lightweight slash-command TextWatcher to composer EditTexts when active. */
    public static void attachMacroWatcherToComposer(final EditText editText) {
        if (editText == null) return;
        MessengerWave13Helpers.applyIncognitoKeyboardIfEnabled(editText);
        boolean needWatcher = MessengerSettings.isActive(MessengerPatchFeature.X0R_QUICK_MACROS)
                || MessengerSettings.isActive(MessengerPatchFeature.X0R_SENSITIVE_LEAK_GUARD);
        if (!needWatcher) return;
        if (Boolean.TRUE.equals(ATTACHED_MACRO_WATCHERS.get(editText))) return;
        try {
            ATTACHED_MACRO_WATCHERS.put(editText, Boolean.TRUE);
            editText.addTextChangedListener(new TextWatcher() {
                private boolean selfEdit = false;

                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

                @Override
                public void afterTextChanged(Editable s) {
                    if (selfEdit || s == null) return;
                    if (MessengerSettings.isActive(MessengerPatchFeature.X0R_QUICK_MACROS)) {
                        String text = s.toString();
                        // Trigger expansion when user types a trailing space after a slash command
                        if (text.startsWith("/") && text.endsWith(" ") && text.length() >= 3) {
                            String expanded = expandSlashCommand(text.substring(0, text.length() - 1));
                            if (expanded != null) {
                                selfEdit = true;
                                try {
                                    s.replace(0, s.length(), expanded);
                                } finally {
                                    selfEdit = false;
                                }
                            }
                        }
                    }
                    MessengerWave12Helpers.onComposerTextChanged(editText, s);
                }
            });
        } catch (Throwable ignored) {}
    }

    public static void showQuickMacrosGlassSheet(final Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        final MessengerSettingsUi ui = new MessengerSettingsUi(act, MessengerSettings.resolveUiLight(act));
        final ScrollView scroller = new ScrollView(act);
        scroller.setVerticalScrollBarEnabled(false);
        final LinearLayout content = ui.column();
        scroller.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final Dialog[] dlgRef = new Dialog[1];

        // 1) Built-in Dynamic Slash Commands Strip (/calc, /time, /date, /now)
        ui.add(content, ui.text(MessengerI18n.t("Lệnh hệ thống tích hợp sẵn (chạm để thử)", "Built-in live slash commands (tap to copy)"),
                12.5f, ui.muted, true), 0);
        MessengerSettingsUi.WrapFlowLayout cmdChips = new MessengerSettingsUi.WrapFlowLayout(act, ui.dp(6), ui.dp(6));
        String[][] builtIns = {
                {"/calc 250000*4", MessengerI18n.t("/calc Tính nhẩm", "/calc Calculator")},
                {"/time", MessengerI18n.t("/time Giờ hiện tại", "/time Current time")},
                {"/date", MessengerI18n.t("/date Ngày hôm nay", "/date Today's date")},
                {"/now", MessengerI18n.t("/now Ngày + giờ", "/now Full timestamp")}
        };
        for (final String[] item : builtIns) {
            Button chip = ui.pillChip(item[1], false);
            chip.setOnClickListener(v -> {
                String out = expandSlashCommand(item[0]);
                if (out != null) {
                    ClipboardManager cm = (ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("x0r_cmd", out));
                    Toast.makeText(act, MessengerI18n.t("⚡ Đã chạy & sao chép: " + out, "⚡ Evaluated & copied: " + out),
                            Toast.LENGTH_SHORT).show();
                }
            });
            cmdChips.addView(chip);
        }
        ui.add(content, cmdChips, 6);

        // 2) Interactive /calc Live Tester Card
        LinearLayout calcCard = ui.card();
        calcCard.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12));
        ui.add(calcCard, ui.text(MessengerI18n.t("🧮 Thử nhanh lệnh /calc", "🧮 Live /calc evaluator"), 13f, ui.accent, true), 0);
        LinearLayout calcRow = ui.row();
        final EditText calcInput = ui.pillField("250000*4 + 50000", 64, true);
        calcRow.addView(calcInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView calcResult = ui.text("= ...", 13.5f, ui.success, true);
        calcResult.setPadding(ui.dp(10), 0, 0, 0);
        calcRow.addView(calcResult);
        calcInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                Double number = evaluateSimpleArithmetic(s == null ? null : s.toString());
                calcResult.setText(number != null && Double.isFinite(number)
                        ? "= " + new DecimalFormat("#,###.####").format(number) : "= ...");
            }
        });
        ui.add(calcCard, calcRow, 8);
        ui.add(content, calcCard, 12);

        // 3) User Custom Slash Macros List (Copy / Edit / Delete)
        Map<String, String> macros = getMacros();
        ui.add(content, ui.text(MessengerI18n.t(
                "Danh sách lệnh gõ tắt (" + macros.size() + " mẫu)",
                "Saved slash commands (" + macros.size() + ")"), 12.5f, ui.muted, true), 14);

        for (final Map.Entry<String, String> entry : macros.entrySet()) {
            LinearLayout card = ui.card();
            card.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12));

            LinearLayout topRow = ui.row();
            TextView keyBadge = ui.text(entry.getKey(), 13f, ui.onAccent, true);
            keyBadge.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            keyBadge.setPadding(ui.dp(10), ui.dp(4), ui.dp(10), ui.dp(4));
            keyBadge.setBackground(ui.cobaltGradientBg(10));
            topRow.addView(keyBadge);

            View spacer = new View(act);
            topRow.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

            Button copyBtn = ui.pillChip(MessengerI18n.t("Chép", "Copy"), true);
            copyBtn.setOnClickListener(v -> {
                ClipboardManager cm = (ClipboardManager) act.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("x0r_macro", entry.getValue()));
                }
                Toast.makeText(act, MessengerI18n.t(
                        "📋 Đã sao chép mẫu " + entry.getKey() + " — dán vào ô chat ngay!",
                        "📋 Copied macro " + entry.getKey() + " to clipboard!"), Toast.LENGTH_SHORT).show();
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            });
            topRow.addView(copyBtn);

            Button editBtn = ui.pillChip(MessengerI18n.t("Sửa", "Edit"), false);
            LinearLayout.LayoutParams ebLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ebLp.setMarginStart(ui.dp(6));
            editBtn.setOnClickListener(v -> {
                if (dlgRef[0] != null) dlgRef[0].dismiss();
                showMacroEditorSheet(act, entry.getKey(), entry.getValue());
            });
            topRow.addView(editBtn, ebLp);

            Button delBtn = ui.pillChip(MessengerI18n.t("Xóa", "Del"), false);
            delBtn.setTextColor(ui.error);
            LinearLayout.LayoutParams dbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dbLp.setMarginStart(ui.dp(6));
            delBtn.setOnClickListener(v -> {
                removeMacro(entry.getKey());
                Toast.makeText(act, MessengerI18n.t("🗑️ Đã xóa lệnh " + entry.getKey(), "🗑️ Deleted " + entry.getKey()),
                        Toast.LENGTH_SHORT).show();
                if (dlgRef[0] != null) dlgRef[0].dismiss();
                showQuickMacrosGlassSheet(act);
            });
            topRow.addView(delBtn, dbLp);

            ui.add(card, topRow, 0);
            TextView valTv = ui.text(MessengerI18n.t("Đã ẩn nội dung mẫu", "Saved text hidden"), 13f, ui.muted, false);
            valTv.setMaxLines(3);
            ui.add(card, valTv, 8);
            ui.add(content, card, 8);
        }

        Button addBtn = ui.primaryButton(MessengerI18n.t("+ Thêm lệnh gõ tắt mới", "+ Add new slash command"));
        addBtn.setOnClickListener(v -> {
            if (dlgRef[0] != null) dlgRef[0].dismiss();
            showMacroEditorSheet(act, "", "");
        });
        ui.add(content, addBtn, 14);

        dlgRef[0] = MessengerSettingsDialog.showAuroraSheetDialog(
                act, ui,
                MessengerI18n.t("⚡ Studio Lệnh Gõ Tắt & /calc", "⚡ Slash Commands & Quick Macros"),
                MessengerI18n.t("Gõ /lệnh + dấu cách trong khung chat để tự động bung nội dung",
                        "Type /command + space in any chat composer to auto-expand"),
                scroller,
                null, null,
                MessengerI18n.t("Đóng", "Close"));
    }

    private static void showMacroEditorSheet(final Activity act, final String existingKey, final String existingVal) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        final MessengerSettingsUi ui = new MessengerSettingsUi(act, MessengerSettings.resolveUiLight(act));
        LinearLayout body = ui.column();
        boolean editing = existingKey != null && !existingKey.isEmpty();

        ui.add(body, ui.text(MessengerI18n.t("Tên lệnh bắt đầu bằng dấu / (VD: /stk, /dc, /ship)",
                "Command trigger starting with / (e.g. /bank, /addr)"), 12.5f, ui.muted, true), 0);
        final EditText keyEt = ui.pillField(MessengerI18n.t("VD: /stk", "e.g. /bank"), 32, true);
        if (editing) keyEt.setHint(MessengerI18n.t("Để trống để giữ tên cũ", "Leave blank to keep the name"));
        keyEt.setSaveEnabled(false);
        keyEt.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        ui.add(body, keyEt, 6);

        ui.add(body, ui.text(MessengerI18n.t("Nội dung tự động bung ra khi gõ lệnh:",
                "Full text expanded when trigger is typed:"), 12.5f, ui.muted, true), 12);
        final EditText valEt = ui.pillField(MessengerI18n.t("Nhập nội dung tin nhắn mẫu...", "Enter full expansion text..."), 1000, false);
        valEt.setMinLines(3);
        valEt.setGravity(Gravity.TOP | Gravity.START);
        if (editing) valEt.setHint(MessengerI18n.t("Để trống để giữ nội dung cũ", "Leave blank to keep saved text"));
        valEt.setSaveEnabled(false);
        valEt.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        ui.add(body, valEt, 6);

        MessengerSettingsDialog.showAuroraSheetDialog(
                act, ui,
                editing ? MessengerI18n.t("✏️ Sửa lệnh gõ tắt", "✏️ Edit Slash Command")
                        : MessengerI18n.t("✨ Tạo lệnh gõ tắt mới", "✨ New Slash Command"),
                MessengerI18n.t("Hỗ trợ dùng ngay trong mọi cuộc trò chuyện Messenger",
                        "Available immediately in every Messenger chat composer"),
                body,
                MessengerI18n.t("Lưu lệnh", "Save command"),
                () -> {
                    String k = keyEt.getText().toString().trim();
                    String v = valEt.getText().toString().trim();
                    if (editing && k.isEmpty()) k = existingKey;
                    if (editing && v.isEmpty()) v = existingVal;
                    if (k.isEmpty() || v.isEmpty()) {
                        Toast.makeText(act, MessengerI18n.t("Vui lòng nhập cả tên lệnh và nội dung.",
                                "Please enter both command trigger and text."), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String normalized = (k.startsWith("/") ? k : "/" + k).toLowerCase(Locale.ROOT);
                    if (editing && !normalized.equalsIgnoreCase(existingKey)) {
                        if (getMacros().containsKey(normalized)) {
                            Toast.makeText(act, MessengerI18n.t("Tên lệnh đã được dùng.", "Command already exists."),
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }
                        removeMacro(existingKey);
                    }
                    putMacro(k, v);
                    Toast.makeText(act, MessengerI18n.t("✅ Đã lưu lệnh " + (k.startsWith("/") ? k : "/" + k),
                            "✅ Saved command " + (k.startsWith("/") ? k : "/" + k)), Toast.LENGTH_SHORT).show();
                    showQuickMacrosGlassSheet(act);
                },
                MessengerI18n.t("Quay lại", "Back"));
    }

    // ── 3. Free Voice Playback Speed Studio (0.75x – 3.0x) ──────────────────

    public static float getVoicePlaybackSpeed() {
        float s = cachedVoiceSpeed;
        if (s > 0f) return s;
        float stored = clampVoiceSpeed(MessengerSettings.getWave10VoiceSpeed());
        cachedVoiceSpeed = stored;
        return stored;
    }

    public static void setVoicePlaybackSpeed(float speed) {
        float clamped = clampVoiceSpeed(speed);
        cachedVoiceSpeed = clamped;
        MessengerSettings.setWave10VoiceSpeed(clamped);
    }

    static float clampVoiceSpeed(float speed) {
        if (Float.isNaN(speed) || Float.isInfinite(speed) || speed <= 0f) return 1.0f;
        return Math.max(0.5f, Math.min(3.0f, speed));
    }

    /** Applies the user's chosen voice speed to any Android MediaPlayer when active. */
    public static void applyVoicePlaybackSpeed(MediaPlayer mp) {
        if (mp == null || !MessengerSettings.isActive(MessengerPatchFeature.X0R_VOICE_SPEED_STUDIO)) return;
        float speed = getVoicePlaybackSpeed();
        if (Math.abs(speed - 1.0f) < 0.01f) return;
        try {
            PlaybackParams params = mp.getPlaybackParams();
            if (params == null) params = new PlaybackParams();
            params.setSpeed(speed);
            mp.setPlaybackParams(params);
        } catch (Throwable t) {
            MessengerLogger.w("applyVoicePlaybackSpeed skipped: " + t.getMessage());
        }
    }

    public static void showVoiceSpeedGlassSheet(final Activity act) {
        if (act == null || act.isFinishing()) return;
        final float cur = getVoicePlaybackSpeed();
        LinearLayout content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);
        final Dialog[] dlgRef = new Dialog[1];
        for (final float spd : VOICE_SPEEDS) {
            boolean selected = Math.abs(spd - cur) < 0.05f;
            String label = String.format(Locale.US, "%.2gx", spd);
            String desc = spd == 1.0f
                    ? MessengerI18n.t("Tốc độ mặc định chuẩn", "Standard default speed")
                    : (spd > 2.0f
                            ? MessengerI18n.t("Siêu tốc vượt giới hạn 2x của Meta", "Turbo speed beyond Meta's 2x cap")
                            : MessengerI18n.t("Nghe mượt mà rõ giọng", "Smooth clear playback"));
            content.addView(buildGlassOptionRow(act,
                    MessengerI18n.t("Tốc độ " + label, "Speed " + label),
                    desc, selected ? "✓ Đang chọn" : label, selected, v -> {
                        setVoicePlaybackSpeed(spd);
                        Toast.makeText(act, MessengerI18n.t(
                                "🎙️ Đã đặt tốc độ phát Voice: " + label,
                                "🎙️ Voice playback speed set to " + label), Toast.LENGTH_SHORT).show();
                        if (dlgRef[0] != null) dlgRef[0].dismiss();
                    }));
        }
        dlgRef[0] = showLiquidGlassBottomSheet(act,
                MessengerI18n.t("🎙️ Tốc Độ Nghe Voice", "🎙️ Voice Speed Studio"),
                MessengerI18n.t("Tự do chọn từ 0.75x đến 3.0x cho mọi tin nhắn thoại",
                        "Choose any speed from 0.75x up to 3.0x for voice notes"),
                content);
    }

    // ── 4. Privacy Anti-Peep Blur Mode ──────────────────────────────────────

    public static boolean isPrivacyBlurActive() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_PRIVACY_BLUR_MODE) && !privacyPeekTemporaryOff;
    }

    public static void applyPrivacyBlurToActivity(final Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                ViewGroup decor = (ViewGroup) act.getWindow().getDecorView();
                View existing = decor.findViewWithTag(PRIVACY_SHIELD_TAG);
                if (!isPrivacyBlurActive()) {
                    if (existing != null) decor.removeView(existing);
                    clearContentBlur(act);
                    return;
                }
                if (Build.VERSION.SDK_INT >= 31) {
                    Api31BlurHelper.setContentBlur(act, 22f);
                }
                if (existing != null) return;
                FrameLayout pillHost = new FrameLayout(act);
                pillHost.setTag(PRIVACY_SHIELD_TAG);
                if (Build.VERSION.SDK_INT < 31) {
                    pillHost.setBackgroundColor(0xCC090E1A);
                }
                TextView peekBtn = new TextView(act);
                peekBtn.setText(MessengerI18n.t("🙈 Chống nhìn trộm · Chạm hé xem 5s", "🙈 Anti-Peep · Tap to peek 5s"));
                peekBtn.setTextColor(Color.WHITE);
                peekBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                peekBtn.setTypeface(Typeface.DEFAULT_BOLD);
                peekBtn.setPadding(dp(act, 14), dp(act, 8), dp(act, 14), dp(act, 8));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(0xB80F172A);
                bg.setCornerRadius(dp(act, 20));
                bg.setStroke(dp(act, 1), 0x8038BDF8);
                peekBtn.setBackground(bg);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
                lp.bottomMargin = dp(act, 92);
                peekBtn.setOnClickListener(v -> {
                    privacyPeekTemporaryOff = true;
                    applyPrivacyBlurToActivity(act);
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        privacyPeekTemporaryOff = false;
                        applyPrivacyBlurToActivity(act);
                    }, 5_000L);
                });
                pillHost.addView(peekBtn, lp);
                decor.addView(pillHost, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            } catch (Throwable ignored) {}
        });
    }

    private static void clearContentBlur(Activity act) {
        if (Build.VERSION.SDK_INT >= 31) {
            Api31BlurHelper.clearContentBlur(act);
        }
    }

    @TargetApi(31)
    private static final class Api31BlurHelper {
        static void setContentBlur(Activity act, float radius) {
            try {
                View content = act.findViewById(android.R.id.content);
                if (content != null) {
                    content.setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP));
                }
            } catch (Throwable ignored) {}
        }

        static void clearContentBlur(Activity act) {
            try {
                View content = act.findViewById(android.R.id.content);
                if (content != null) content.setRenderEffect(null);
            } catch (Throwable ignored) {}
        }
    }

    // ── 5. Per-Chat Custom Wallpaper ────────────────────────────────────────

    public static String getThreadWallpaperPath(String threadKey) {
        if (threadKey == null || threadKey.trim().isEmpty()) return "";
        if (cachedWallpapers == null) {
            cachedWallpapers = parseStringMapJson(MessengerSettings.getWave10WallpapersJson());
        }
        String p = cachedWallpapers.get(threadKey.trim());
        return p != null ? p : "";
    }

    public static void setThreadWallpaperPath(String threadKey, String filePath) {
        if (threadKey == null || threadKey.trim().isEmpty()) return;
        Map<String, String> next = new LinkedHashMap<>(
                cachedWallpapers != null ? cachedWallpapers : parseStringMapJson(MessengerSettings.getWave10WallpapersJson()));
        if (filePath == null || filePath.trim().isEmpty()) {
            next.remove(threadKey.trim());
        } else {
            next.put(threadKey.trim(), filePath.trim());
        }
        cachedWallpapers = Collections.unmodifiableMap(next);
        MessengerSettings.setWave10WallpapersJson(encodeStringMapJson(next));
    }

    public static void applyWallpaperForThread(final Activity act, final String threadKey) {
        if (act == null || !MessengerSettings.isActive(MessengerPatchFeature.X0R_CUSTOM_WALLPAPER)) return;
        final String path = getThreadWallpaperPath(threadKey);
        if (path.isEmpty()) return;
        final File f = new File(path);
        if (!f.isFile() || !f.canRead()) return;
        IO_EXEC.execute(() -> {
            final Bitmap bmp = BitmapFactory.decodeFile(f.getAbsolutePath());
            if (bmp == null) return;
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    View content = act.findViewById(android.R.id.content);
                    if (content instanceof FrameLayout) {
                        FrameLayout fl = (FrameLayout) content;
                        View old = fl.findViewWithTag(WALLPAPER_TAG);
                        if (old != null) fl.removeView(old);
                        ImageView bgIv = new ImageView(act);
                        bgIv.setTag(WALLPAPER_TAG);
                        bgIv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        bgIv.setImageDrawable(new BitmapDrawable(act.getResources(), bmp));
                        bgIv.setAlpha(0.26f);
                        fl.addView(bgIv, 0, new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    }
                } catch (Throwable ignored) {}
            });
        });
    }

    // ── 6. Avatar HD Zoom & Saver ───────────────────────────────────────────

    public static void showAvatarZoomGlassDialog(final Activity act, final String avatarUrl, final String displayName) {
        if (act == null || act.isFinishing() || avatarUrl == null || avatarUrl.trim().isEmpty()) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_AVATAR_HD_VIEWER)) return;
        MessengerStoryQualityDownloader.showLiquidGlassPickerForUrl(act, avatarUrl, false,
                MessengerI18n.t("🔍 Ảnh Đại Diện HD" + (displayName != null && !displayName.isEmpty() ? " · " + displayName : ""),
                        "🔍 Avatar HD Viewer" + (displayName != null && !displayName.isEmpty() ? " · " + displayName : "")));
    }

    // ── 7. Custom Double-Tap Gesture ────────────────────────────────────────

    public static String getDoubleTapMode() {
        String m = cachedDoubleTapMode;
        if (m != null) return m;
        String stored = normalizeDoubleTapMode(MessengerSettings.getWave10DoubleTapMode());
        cachedDoubleTapMode = stored;
        return stored;
    }

    public static void setDoubleTapMode(String mode) {
        String norm = normalizeDoubleTapMode(mode);
        cachedDoubleTapMode = norm;
        MessengerSettings.setWave10DoubleTapMode(norm);
    }

    static String normalizeDoubleTapMode(String raw) {
        if (DOUBLE_TAP_DISABLE.equalsIgnoreCase(raw)) return DOUBLE_TAP_DISABLE;
        if (DOUBLE_TAP_COPY.equalsIgnoreCase(raw)) return DOUBLE_TAP_COPY;
        if (DOUBLE_TAP_TRANSLATE.equalsIgnoreCase(raw)) return DOUBLE_TAP_TRANSLATE;
        return DOUBLE_TAP_STOCK;
    }

    /** Returns true to block Messenger's accidental double-tap heart reaction when customized. */
    public static boolean shouldSuppressDoubleTapReaction() {
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_DOUBLE_TAP_ACTION)) return false;
        return !DOUBLE_TAP_STOCK.equals(getDoubleTapMode());
    }

    public static void showDoubleTapModeGlassSheet(final Activity act) {
        if (act == null || act.isFinishing()) return;
        final String cur = getDoubleTapMode();
        LinearLayout content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);
        final Dialog[] dlgRef = new Dialog[1];
        String[][] items = new String[][]{
                {DOUBLE_TAP_STOCK, MessengerI18n.t("Mặc định (Thả cảm xúc)", "Default (React)"),
                        MessengerI18n.t("Giữ nguyên hành vi chạm đúp thả tim gốc", "Keep stock double-tap reaction")},
                {DOUBLE_TAP_DISABLE, MessengerI18n.t("Tắt chạm đúp (Chống bấm nhầm)", "Disable double-tap (Anti-accident)"),
                        MessengerI18n.t("Chặn hoàn toàn việc thả tim nhầm khi đọc tin cũ", "Completely prevents accidental heart reactions")},
                {DOUBLE_TAP_COPY, MessengerI18n.t("Chặn thả tim + Ưu tiên Sao chép", "Block reaction + Copy focus"),
                        MessengerI18n.t("Ngăn thả cảm xúc nhầm để sao chép tin nhắn an toàn", "Blocks accidental reaction for safe copying")},
                {DOUBLE_TAP_TRANSLATE, MessengerI18n.t("Chặn thả tim + Ưu tiên Dịch", "Block reaction + Translate focus"),
                        MessengerI18n.t("Ngăn thả cảm xúc nhầm khi dùng dịch tại chỗ", "Blocks accidental reaction when reading foreign chats")}
        };
        for (final String[] it : items) {
            boolean sel = it[0].equals(cur);
            content.addView(buildGlassOptionRow(act, it[1], it[2], sel ? "✓" : "Chọn", sel, v -> {
                setDoubleTapMode(it[0]);
                Toast.makeText(act, MessengerI18n.t("✅ Đã đổi cử chỉ chạm đúp: " + it[1],
                        "✅ Double-tap mode: " + it[1]), Toast.LENGTH_SHORT).show();
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            }));
        }
        dlgRef[0] = showLiquidGlassBottomSheet(act,
                MessengerI18n.t("👆 Cử Chỉ Chạm Đúp Tin Nhắn", "👆 Custom Double-Tap Gesture"),
                MessengerI18n.t("Chống thả tim nhầm khi lướt lại tin nhắn cũ",
                        "Stop accidental heart reactions while scrolling history"),
                content);
    }

    // ── 8. 1-Tap Smart Cache Cleaner (Zero Vault / Login Loss) ──────────────

    /** Computes total reclaimable bytes inside safe Messenger cache folders only. */
    public static long scanSafeCacheBytes(Context ctx) {
        if (ctx == null) return 0L;
        return scanSafeCacheBytesInDir(ctx.getCacheDir());
    }

    static long scanSafeCacheBytesInDir(File cacheDir) {
        if (cacheDir == null || !cacheDir.isDirectory()) return 0L;
        long total = 0L;
        for (String name : SAFE_CACHE_DIRS) {
            total += dirSizeRecursive(new File(cacheDir, name));
        }
        File[] top = cacheDir.listFiles();
        if (top != null) {
            for (File f : top) {
                if (f != null && f.isFile() && f.getName().startsWith("zaxor_photo_")) {
                    total += f.length();
                }
            }
        }
        return total;
    }

    /** Deletes ONLY safe Messenger media cache directories; NEVER touches login, prefs, or X0R Vault. */
    public static long cleanSafeCache(Context ctx) {
        if (ctx == null) return 0L;
        return cleanSafeCacheInDir(ctx.getCacheDir());
    }

    static long cleanSafeCacheInDir(File cacheDir) {
        if (cacheDir == null || !cacheDir.isDirectory()) return 0L;
        long freed = 0L;
        for (String name : SAFE_CACHE_DIRS) {
            File target = new File(cacheDir, name);
            if (target.exists()) {
                freed += deleteChildrenRecursive(target);
            }
        }
        File[] top = cacheDir.listFiles();
        if (top != null) {
            for (File f : top) {
                if (f != null && f.isFile() && f.getName().startsWith("zaxor_photo_")) {
                    long len = f.length();
                    if (f.delete()) freed += len;
                }
            }
        }
        return freed;
    }

    public static void showSmartCacheCleanerGlassSheet(final Activity act) {
        if (act == null || act.isFinishing()) return;
        LinearLayout content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);
        final TextView sizeInfo = new TextView(act);
        sizeInfo.setText(MessengerI18n.t("⏳ Đang quét dung lượng rác cache...", "⏳ Scanning Messenger cache..."));
        sizeInfo.setTextColor(0xFF38BDF8);
        sizeInfo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        sizeInfo.setTypeface(Typeface.DEFAULT_BOLD);
        sizeInfo.setPadding(dp(act, 4), dp(act, 4), dp(act, 4), dp(act, 12));
        content.addView(sizeInfo);

        final Dialog[] dlgRef = new Dialog[1];
        View cleanBtn = buildGlassOptionRow(act,
                MessengerI18n.t("🧹 Dọn sạch rác cache ngay", "🧹 Clean Messenger cache now"),
                MessengerI18n.t("An toàn 100% · Giữ nguyên nick đăng nhập & Kho tin nhắn thu hồi X0R",
                        "100% safe · Preserves login session & X0R Recalled Vault"),
                MessengerI18n.t("Dọn ngay", "Clean"), true, v -> {
                    IO_EXEC.execute(() -> {
                        final long freed = cleanSafeCache(act.getApplicationContext());
                        new Handler(Looper.getMainLooper()).post(() -> {
                            Toast.makeText(act, MessengerI18n.t(
                                    "✅ Đã giải phóng " + MessengerStoryQualityDownloader.formatHumanSize(freed) + " rác cache!",
                                    "✅ Reclaimed " + MessengerStoryQualityDownloader.formatHumanSize(freed) + " of cache!"),
                                    Toast.LENGTH_LONG).show();
                            if (dlgRef[0] != null) dlgRef[0].dismiss();
                        });
                    });
                });
        content.addView(cleanBtn);

        dlgRef[0] = showLiquidGlassBottomSheet(act,
                MessengerI18n.t("🧹 Dọn Rác Cache Thông Minh", "🧹 Smart Cache Cleaner"),
                MessengerI18n.t("Xóa ảnh tạm & bộ đệm video thừa của Messenger",
                        "Purges bloated Messenger media/temp caches safely"),
                content);

        IO_EXEC.execute(() -> {
            final long bytes = scanSafeCacheBytes(act.getApplicationContext());
            new Handler(Looper.getMainLooper()).post(() -> sizeInfo.setText(MessengerI18n.t(
                    "📦 Rác cache có thể dọn: " + MessengerStoryQualityDownloader.formatHumanSize(bytes),
                    "📦 Reclaimable cache: " + MessengerStoryQualityDownloader.formatHumanSize(bytes))));
        });
    }

    // ── Shared Liquid Glass Bottom Sheet Builder (API 31+ Real Blur + API 26 Fallback) ──

    private static Dialog showLiquidGlassBottomSheet(
            final Activity act, String title, String subtitle, View bodyContent) {
        final Dialog dialog = new Dialog(act);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        final boolean hasRealBlur = Build.VERSION.SDK_INT >= 31;
        LinearLayout sheet = new LinearLayout(act);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable sheetBg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                hasRealBlur ? new int[]{0x7A0D1629, 0x94070C18} : new int[]{0xEC0C1324, 0xF5060A14});
        float rTop = dp(act, 28);
        sheetBg.setCornerRadii(new float[]{rTop, rTop, rTop, rTop, 0f, 0f, 0f, 0f});
        sheetBg.setStroke(dp(act, 1), 0x59BAE6FD);
        sheet.setBackground(sheetBg);
        sheet.setClipToOutline(true);
        sheet.setPadding(dp(act, 18), dp(act, 12), dp(act, 18), dp(act, 22));

        View handle = new View(act);
        GradientDrawable hBg = new GradientDrawable();
        hBg.setColor(0x88E2E8F0);
        hBg.setCornerRadius(dp(act, 3));
        handle.setBackground(hBg);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(dp(act, 44), dp(act, 4));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.bottomMargin = dp(act, 14);
        sheet.addView(handle, hlp);

        TextView titleTv = new TextView(act);
        titleTv.setText(title);
        titleTv.setTextColor(0xFFF8FAFC);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
        titleTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        sheet.addView(titleTv);

        TextView subTv = new TextView(act);
        subTv.setText(subtitle);
        subTv.setTextColor(0xFF94A3B8);
        subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(act, 3);
        slp.bottomMargin = dp(act, 14);
        sheet.addView(subTv, slp);

        sheet.addView(bodyContent);

        TextView closeBtn = new TextView(act);
        closeBtn.setText(MessengerI18n.t("Đóng", "Close"));
        closeBtn.setTextColor(0xFFCBD5E1);
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        closeBtn.setTypeface(Typeface.DEFAULT_BOLD);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setPadding(dp(act, 16), dp(act, 12), dp(act, 16), dp(act, 12));
        GradientDrawable cBg = new GradientDrawable();
        cBg.setColor(hasRealBlur ? 0x661E293B : 0xFF1E293B);
        cBg.setCornerRadius(dp(act, 16));
        cBg.setStroke(dp(act, 1), 0x38FFFFFF);
        closeBtn.setBackground(cBg);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(act, 6);
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        sheet.addView(closeBtn, clp);

        dialog.setContentView(sheet);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setGravity(Gravity.BOTTOM);
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
            w.setDimAmount(hasRealBlur ? 0.32f : 0.58f);
            if (Build.VERSION.SDK_INT >= 31) {
                Api31SheetBlur.apply(w);
            }
        }
        sheet.setTranslationY(dp(act, 80));
        sheet.setAlpha(0f);
        sheet.animate().translationY(0f).alpha(1f).setDuration(200).start();
        dialog.show();
        return dialog;
    }

    @TargetApi(31)
    private static final class Api31SheetBlur {
        static void apply(Window w) {
            try {
                w.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                WindowManager.LayoutParams lp = w.getAttributes();
                lp.setBlurBehindRadius(28);
                w.setAttributes(lp);
                w.setBackgroundBlurRadius(64);
            } catch (Throwable ignored) {}
        }
    }

    private static View buildGlassOptionRow(
            Context ctx, String title, String subtitle, String pillText, boolean highlight, View.OnClickListener onClick) {
        final boolean hasRealBlur = Build.VERSION.SDK_INT >= 31;
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(ctx, 14), dp(ctx, 12), dp(ctx, 14), dp(ctx, 12));
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                hasRealBlur
                        ? (highlight ? new int[]{0x6616305C, 0x520F2242} : new int[]{0x4D1E293B, 0x400F172A})
                        : (highlight ? new int[]{0xFF13223D, 0xFF0F1B33} : new int[]{0xFF111827, 0xFF0D1322}));
        bg.setCornerRadius(dp(ctx, 16));
        bg.setStroke(dp(ctx, 1), highlight ? 0x997DD3FC : 0x40E2E8F0);
        card.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(ctx, 9);
        card.setLayoutParams(lp);

        LinearLayout left = new LinearLayout(ctx);
        left.setOrientation(LinearLayout.VERTICAL);
        TextView tv1 = new TextView(ctx);
        tv1.setText(title);
        tv1.setTextColor(0xFFF1F5F9);
        tv1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        tv1.setTypeface(Typeface.DEFAULT_BOLD);
        left.addView(tv1);
        TextView tv2 = new TextView(ctx);
        tv2.setText(subtitle);
        tv2.setTextColor(0xFF94A3B8);
        tv2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        left.addView(tv2);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        llp.rightMargin = dp(ctx, 8);
        card.addView(left, llp);

        TextView pill = new TextView(ctx);
        pill.setText(pillText);
        pill.setTextColor(highlight ? 0xFF38BDF8 : 0xFFE2E8F0);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
        GradientDrawable pbg = new GradientDrawable();
        pbg.setColor(0x73060C1A);
        pbg.setCornerRadius(dp(ctx, 12));
        pbg.setStroke(dp(ctx, 1), highlight ? 0x8038BDF8 : 0x4494A3B8);
        pill.setBackground(pbg);
        card.addView(pill);

        card.setOnClickListener(onClick);
        return card;
    }

    // ── Utilities ───────────────────────────────────────────────────────────

    private static long dirSizeRecursive(File f) {
        if (f == null || !f.exists()) return 0L;
        if (f.isFile()) return f.length();
        long sum = 0L;
        File[] children = f.listFiles();
        if (children != null) {
            for (File c : children) sum += dirSizeRecursive(c);
        }
        return sum;
    }

    private static long deleteChildrenRecursive(File dir) {
        if (dir == null || !dir.exists()) return 0L;
        long freed = 0L;
        File[] children = dir.listFiles();
        if (children != null) {
            for (File c : children) {
                if (c.isDirectory()) {
                    freed += deleteChildrenRecursive(c);
                    //noinspection ResultOfMethodCallIgnored
                    c.delete();
                } else if (c.isFile()) {
                    long len = c.length();
                    if (c.delete()) freed += len;
                }
            }
        }
        return freed;
    }

    private static Map<String, String> parseStringMapJson(String raw) {
        Map<String, String> out = new LinkedHashMap<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            JSONObject obj = new JSONObject(raw);
            Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                String k = it.next();
                String v = obj.optString(k, "");
                if (!k.isEmpty() && !v.isEmpty()) out.put(k, v);
            }
        } catch (Throwable ignored) {}
        return out;
    }

    private static String encodeStringMapJson(Map<String, String> map) {
        JSONObject obj = new JSONObject();
        try {
            for (Map.Entry<String, String> e : map.entrySet()) {
                obj.put(e.getKey(), e.getValue());
            }
        } catch (Throwable ignored) {}
        return obj.toString();
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }

    public static void clearTestState() {
        cachedMacros = null;
        cachedWallpapers = null;
        cachedVoiceSpeed = -1f;
        cachedDoubleTapMode = null;
        privacyPeekTemporaryOff = false;
    }
}
