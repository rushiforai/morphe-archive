/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.text.InputType;
import android.widget.Toast;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.zip.CRC32;

/**
 * Portable {@code .kxprof} Profile Backup &amp; Restore engine shared across all KazeXor apps.
 *
 * <p>Exports Aurora visual/language settings plus registered app feature toggles into a compact,
 * CRC-32 checksummed {@code KXPROF1:} payload while strictly stripping every sensitive preference
 * key (PINs, salts, hashes, auth tokens, passwords, cookies, vault secrets, and PII).</p>
 */
public final class AuroraProfileBackup {
    private AuroraProfileBackup() { }

    public static final String MAGIC_PREFIX = "KXPROF1:";
    public static final int MAX_IMPORT_CHARS = 65_536;

    private static final Pattern SENSITIVE_KEY_PATTERN = Pattern.compile(
        "(?i)(pin|pass|pwd|secret|token|salt|hash|auth|cookie|key|decoy|vault|session|oauth|credential|email|phone|account|imei|uuid)"
    );

    private static final char[] B64URL =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_".toCharArray();

    /** Per-app adapter exposing non-sensitive feature preferences for portable backup/restore. */
    public interface AppProfileAdapter {
        Map<String, Object> exportNonSensitivePrefs(Context ctx);
        int importNonSensitivePrefs(Context ctx, Map<String, Object> entries);
    }

    public static final class ImportResult {
        public final boolean ok;
        public final String appTag;
        public final int importedKeys;
        public final int skippedSensitiveKeys;
        public final String error;

        public ImportResult(boolean ok, String appTag, int importedKeys, int skippedSensitiveKeys, String error) {
            this.ok = ok;
            this.appTag = appTag;
            this.importedKeys = importedKeys;
            this.skippedSensitiveKeys = skippedSensitiveKeys;
            this.error = error;
        }
    }

    private static final Map<String, AppProfileAdapter> ADAPTERS = new ConcurrentHashMap<>();

    public static void registerAppAdapter(String appKey, AppProfileAdapter adapter) {
        if (appKey == null || appKey.trim().isEmpty()) return;
        if (adapter == null) {
            ADAPTERS.remove(appKey.trim());
        } else {
            ADAPTERS.put(appKey.trim(), adapter);
        }
    }

    /** Returns true if a preference key must NEVER be exported or imported in portable profiles. */
    public static boolean isSensitiveKey(String key) {
        if (key == null || key.trim().isEmpty()) return true;
        return SENSITIVE_KEY_PATTERN.matcher(key).find();
    }

    /** Exports a sanitized, CRC-32-verified {@code KXPROF1:...} portable profile string. */
    public static String exportProfile(String appTag, AuroraConfig cfg, Map<String, Object> appPrefs) {
        String safeApp = sanitizeToken(appTag != null && !appTag.trim().isEmpty() ? appTag.trim() : "KazeXor");
        StringBuilder lines = new StringBuilder();
        lines.append("app=").append(safeApp).append('\n');
        if (cfg != null) {
            lines.append("a.perf=").append(cfg.perfMode).append('\n');
            lines.append("a.theme=").append(cfg.themePreset).append('\n');
            lines.append("a.surface=").append(cfg.surfaceMode).append('\n');
            lines.append("a.density=").append(cfg.density).append('\n');
            lines.append("a.banner=").append(cfg.bannerStyle).append('\n');
            lines.append("a.glow=").append(cfg.bannerGlow ? 1 : 0).append('\n');
            lines.append("a.haptics=").append(cfg.haptics ? 1 : 0).append('\n');
            lines.append("a.hr=").append(cfg.highRefreshRate ? 1 : 0).append('\n');
        }
        if (appPrefs != null) {
            List<String> keys = new ArrayList<>(appPrefs.keySet());
            Collections.sort(keys);
            for (String k : keys) {
                if (isSensitiveKey(k)) continue;
                Object v = appPrefs.get(k);
                if (v == null) continue;
                String safeK = sanitizeToken(k);
                if (safeK.isEmpty()) continue;
                if (v instanceof Boolean) {
                    lines.append("p.b.").append(safeK).append('=').append(((Boolean) v) ? "1" : "0").append('\n');
                } else if (v instanceof Integer) {
                    lines.append("p.i.").append(safeK).append('=').append(v).append('\n');
                } else if (v instanceof Long) {
                    lines.append("p.l.").append(safeK).append('=').append(v).append('\n');
                } else if (v instanceof Float) {
                    lines.append("p.f.").append(safeK).append('=').append(v).append('\n');
                } else if (v instanceof String) {
                    String sv = AuroraRedactor.redact((String) v);
                    if (sv.length() <= 512) {
                        lines.append("p.s.").append(safeK).append('=').append(escapeValue(sv)).append('\n');
                    }
                }
            }
        }
        byte[] payload = lines.toString().getBytes(StandardCharsets.UTF_8);
        String crcHex = String.format(Locale.US, "%08X", crc32(payload));
        return MAGIC_PREFIX + crcHex + ":" + base64UrlEncode(payload);
    }

    /** Parses, verifies CRC-32, strips any sensitive keys, and returns parsed entries. */
    public static ImportResult parseProfile(String raw, Map<String, Object> outAurora, Map<String, Object> outApp) {
        if (raw == null) return new ImportResult(false, "", 0, 0, "Empty profile");
        String trimmed = raw.trim();
        if (trimmed.length() > MAX_IMPORT_CHARS) {
            return new ImportResult(false, "", 0, 0, "Profile exceeds 64 KB limit");
        }
        if (!trimmed.startsWith(MAGIC_PREFIX)) {
            return new ImportResult(false, "", 0, 0, "Invalid KXPROF1 header");
        }
        String rest = trimmed.substring(MAGIC_PREFIX.length());
        int colon = rest.indexOf(':');
        if (colon != 8 || colon + 1 >= rest.length()) {
            return new ImportResult(false, "", 0, 0, "Malformed checksum header");
        }
        String expectedCrc = rest.substring(0, 8).toUpperCase(Locale.US);
        byte[] payload = base64UrlDecode(rest.substring(colon + 1));
        if (payload == null || payload.length == 0) {
            return new ImportResult(false, "", 0, 0, "Corrupt base64 payload");
        }
        String actualCrc = String.format(Locale.US, "%08X", crc32(payload));
        if (!expectedCrc.equals(actualCrc)) {
            return new ImportResult(false, "", 0, 0, "CRC-32 checksum mismatch");
        }
        String text = new String(payload, StandardCharsets.UTF_8);
        String appTag = "";
        int imported = 0;
        int skipped = 0;
        for (String line : text.split("\n")) {
            int eq = line.indexOf('=');
            if (eq <= 0) continue;
            String k = line.substring(0, eq);
            String v = line.substring(eq + 1);
            if ("app".equals(k)) {
                appTag = v;
            } else if (k.startsWith("a.")) {
                if (outAurora != null) outAurora.put(k.substring(2), v);
                imported++;
            } else if (k.startsWith("p.") && k.length() > 4 && k.charAt(3) == '.') {
                char type = k.charAt(2);
                String prefKey = k.substring(4);
                if (isSensitiveKey(prefKey)) {
                    skipped++;
                    continue;
                }
                if (outApp != null) {
                    try {
                        if (type == 'b') {
                            outApp.put(prefKey, "1".equals(v) || "true".equalsIgnoreCase(v));
                            imported++;
                        } else if (type == 'i') {
                            outApp.put(prefKey, Integer.parseInt(v));
                            imported++;
                        } else if (type == 'l') {
                            outApp.put(prefKey, Long.parseLong(v));
                            imported++;
                        } else if (type == 'f') {
                            outApp.put(prefKey, Float.parseFloat(v));
                            imported++;
                        } else if (type == 's') {
                            outApp.put(prefKey, unescapeValue(v));
                            imported++;
                        }
                    } catch (NumberFormatException ignored) { }
                }
            }
        }
        return new ImportResult(true, appTag, imported, skipped, "");
    }

    /** Convenience helper for apps using a standard SharedPreferences file. */
    public static AppProfileAdapter sharedPrefsAdapter(final String prefsFileName) {
        return new AppProfileAdapter() {
            @Override
            public Map<String, Object> exportNonSensitivePrefs(Context ctx) {
                Map<String, Object> out = new LinkedHashMap<>();
                if (ctx == null) return out;
                try {
                    SharedPreferences sp = ctx.getSharedPreferences(prefsFileName, Context.MODE_PRIVATE);
                    for (Map.Entry<String, ?> e : sp.getAll().entrySet()) {
                        if (!isSensitiveKey(e.getKey()) && e.getValue() != null) {
                            out.put(e.getKey(), e.getValue());
                        }
                    }
                } catch (Throwable ignored) { }
                return out;
            }

            @Override
            public int importNonSensitivePrefs(Context ctx, Map<String, Object> entries) {
                if (ctx == null || entries == null || entries.isEmpty()) return 0;
                int applied = 0;
                try {
                    SharedPreferences.Editor ed = ctx.getSharedPreferences(prefsFileName, Context.MODE_PRIVATE).edit();
                    for (Map.Entry<String, Object> e : entries.entrySet()) {
                        String k = e.getKey();
                        Object v = e.getValue();
                        if (isSensitiveKey(k) || v == null) continue;
                        if (v instanceof Boolean) {
                            ed.putBoolean(k, (Boolean) v);
                            applied++;
                        } else if (v instanceof Integer) {
                            ed.putInt(k, (Integer) v);
                            applied++;
                        } else if (v instanceof Long) {
                            ed.putLong(k, (Long) v);
                            applied++;
                        } else if (v instanceof Float) {
                            ed.putFloat(k, (Float) v);
                            applied++;
                        } else if (v instanceof String) {
                            ed.putString(k, (String) v);
                            applied++;
                        }
                    }
                    ed.apply();
                } catch (Throwable ignored) { }
                return applied;
            }
        };
    }

    /** Opens the Aurora v5.0 Portable .kxprof Backup &amp; Restore Glass Bottom-Sheet. */
    public static Dialog showProfileBackupSheet(Activity activity, AuroraTokens.BrandSpec brand,
            Runnable onImported) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        String lang = AuroraI18n.resolveForAurora(activity, false);
        boolean vi = "vi".equals(lang);
        String appKey = brand != null && brand.appName != null ? brand.appName.trim() : "KazeXor";

        List<AuroraComponents.SheetAction> actions = new ArrayList<>();
        actions.add(AuroraComponents.SheetAction.of(
            vi ? "Xuất & Chép hồ sơ .kxprof (Sạch bảo mật)" : "Export & Copy .kxprof Profile",
            vi ? "Tự lọc bỏ mọi mã PIN, mật khẩu & token • Kèm mã kiểm tra CRC-32"
                : "Auto-strips PINs, passwords & tokens • CRC-32 integrity verified",
            () -> {
                String code = exportCurrentForApp(activity, appKey);
                copyToClipboard(activity, "KazeXor .kxprof", code);
                Toast.makeText(activity,
                    vi ? ("Đã chép hồ sơ .kxprof (" + code.length() + " ký tự)!")
                        : ("Copied .kxprof profile (" + code.length() + " chars)!"),
                    Toast.LENGTH_LONG).show();
            }));
        actions.add(AuroraComponents.SheetAction.of(
            vi ? "Chia sẻ hồ sơ .kxprof sang máy khác" : "Share .kxprof to Another Device",
            vi ? "Gửi nhanh qua Telegram, Drive, Notes hoặc ghi chú cá nhân"
                : "Send via system Share sheet to keep across reinstalls or new phones",
            () -> {
                String code = exportCurrentForApp(activity, appKey);
                try {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain");
                    send.putExtra(Intent.EXTRA_SUBJECT, appKey + " — KazeXor .kxprof Backup");
                    send.putExtra(Intent.EXTRA_TEXT, code);
                    activity.startActivity(Intent.createChooser(send,
                        vi ? "Chia sẻ hồ sơ .kxprof" : "Share .kxprof Profile"));
                } catch (Throwable ignored) {
                    copyToClipboard(activity, "KazeXor .kxprof", code);
                }
            }));
        actions.add(AuroraComponents.SheetAction.of(
            vi ? "Khôi phục từ mã hồ sơ .kxprof" : "Restore from .kxprof Profile",
            vi ? "Dán chuỗi KXPROF1:... đã sao lưu để khôi phục giao diện & công tắc"
                : "Paste a saved KXPROF1:... payload to restore theme & toggles",
            () -> AuroraComponents.showGlassInputModal(activity, brand,
                vi ? "Nhập hồ sơ .kxprof" : "Restore .kxprof Profile",
                vi ? "Dán nguyên chuỗi bắt đầu bằng KXPROF1:" : "Paste the full KXPROF1:... string",
                "KXPROF1:...", "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE,
                MAX_IMPORT_CHARS, vi ? "Khôi phục" : "Restore", raw -> {
                    ImportResult res = importIntoApp(activity, appKey, raw);
                    if (res.ok) {
                        Toast.makeText(activity,
                            vi ? ("Đã khôi phục thành công " + res.importedKeys + " thiết lập!")
                                : ("Restored " + res.importedKeys + " settings successfully!"),
                            Toast.LENGTH_LONG).show();
                        if (onImported != null) onImported.run();
                    } else {
                        Toast.makeText(activity,
                            vi ? ("Hồ sơ .kxprof không hợp lệ: " + res.error)
                                : ("Invalid .kxprof profile: " + res.error),
                            Toast.LENGTH_LONG).show();
                    }
                })));

        return AuroraComponents.showGlassActionSheet(activity, brand,
            vi ? "Sao lưu & Chuyển máy (.kxprof)" : "Portable Profile (.kxprof)",
            vi ? "Chuyển toàn bộ cài đặt X0R sang máy mới • Tuyệt đối không xuất PIN/bí mật"
                : "Move your X0R settings anywhere • Zero PINs or credentials exported",
            actions, vi ? "Đóng" : "Close", null);
    }

    static String exportCurrentForApp(Context ctx, String appKey) {
        AuroraConfig cfg = AuroraConfig.load(ctx);
        AppProfileAdapter adapter = ADAPTERS.get(appKey);
        Map<String, Object> appPrefs = adapter != null ? adapter.exportNonSensitivePrefs(ctx) : null;
        return exportProfile(appKey, cfg, appPrefs);
    }

    static ImportResult importIntoApp(Context ctx, String appKey, String raw) {
        Map<String, Object> auroraMap = new LinkedHashMap<>();
        Map<String, Object> appMap = new LinkedHashMap<>();
        ImportResult parsed = parseProfile(raw, auroraMap, appMap);
        if (!parsed.ok) return parsed;
        try {
            AuroraConfig cfg = AuroraConfig.load(ctx);
            cfg.perfMode = parseIntOr(auroraMap.get("perf"), cfg.perfMode);
            cfg.themePreset = parseIntOr(auroraMap.get("theme"), cfg.themePreset);
            cfg.surfaceMode = parseIntOr(auroraMap.get("surface"), cfg.surfaceMode);
            cfg.density = parseIntOr(auroraMap.get("density"), cfg.density);
            cfg.bannerStyle = parseIntOr(auroraMap.get("banner"), cfg.bannerStyle);
            if (auroraMap.containsKey("glow")) cfg.bannerGlow = "1".equals(auroraMap.get("glow"));
            if (auroraMap.containsKey("haptics")) cfg.haptics = "1".equals(auroraMap.get("haptics"));
            if (auroraMap.containsKey("hr")) cfg.highRefreshRate = "1".equals(auroraMap.get("hr"));
            cfg.save(ctx);
        } catch (Throwable ignored) { }
        AppProfileAdapter adapter = ADAPTERS.get(appKey);
        if (adapter != null && !appMap.isEmpty()) {
            adapter.importNonSensitivePrefs(ctx, appMap);
        }
        return parsed;
    }

    private static int parseIntOr(Object o, int fallback) {
        if (o == null) return fallback;
        try { return Integer.parseInt(String.valueOf(o)); } catch (NumberFormatException e) { return fallback; }
    }

    private static void copyToClipboard(Context ctx, String label, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText(label, text));
        } catch (Throwable ignored) { }
    }

    private static long crc32(byte[] data) {
        CRC32 crc = new CRC32();
        crc.update(data);
        return crc.getValue() & 0xFFFFFFFFL;
    }

    private static String sanitizeToken(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')
                    || c == '_' || c == '-' || c == '.' || c == ' ') {
                sb.append(c);
            }
        }
        return sb.toString().trim();
    }

    private static String escapeValue(String s) {
        return s.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "");
    }

    private static String unescapeValue(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                sb.append(n == 'n' ? '\n' : n);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    static String base64UrlEncode(byte[] data) {
        StringBuilder out = new StringBuilder(((data.length + 2) / 3) * 4);
        int i = 0;
        while (i < data.length) {
            int b0 = data[i++] & 0xFF;
            int b1 = i < data.length ? (data[i++] & 0xFF) : -1;
            int b2 = i < data.length ? (data[i++] & 0xFF) : -1;
            out.append(B64URL[b0 >>> 2]);
            out.append(B64URL[((b0 & 0x03) << 4) | (b1 >= 0 ? (b1 >>> 4) : 0)]);
            if (b1 >= 0) out.append(B64URL[((b1 & 0x0F) << 2) | (b2 >= 0 ? (b2 >>> 6) : 0)]);
            if (b2 >= 0) out.append(B64URL[b2 & 0x3F]);
        }
        return out.toString();
    }

    static byte[] base64UrlDecode(String str) {
        if (str == null || str.isEmpty()) return null;
        int[] map = new int[128];
        for (int i = 0; i < map.length; i++) map[i] = -1;
        for (int i = 0; i < B64URL.length; i++) map[B64URL[i]] = i;
        List<Byte> bytes = new ArrayList<>((str.length() * 3) / 4);
        int val = 0;
        int valb = -8;
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c == '=' || c == '\n' || c == '\r' || c == ' ') continue;
            if (c >= 128 || map[c] < 0) return null;
            val = (val << 6) | map[c];
            valb += 6;
            if (valb >= 0) {
                bytes.add((byte) ((val >>> valb) & 0xFF));
                valb -= 8;
            }
        }
        byte[] out = new byte[bytes.size()];
        for (int i = 0; i < bytes.size(); i++) out[i] = bytes.get(i);
        return out;
    }

    public static void resetForTests() {
        ADAPTERS.clear();
    }
}
