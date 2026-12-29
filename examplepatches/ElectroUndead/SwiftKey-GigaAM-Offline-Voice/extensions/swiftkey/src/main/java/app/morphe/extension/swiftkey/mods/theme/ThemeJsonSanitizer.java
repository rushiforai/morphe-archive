package app.morphe.extension.swiftkey.mods.theme;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tolerant JSON sanitizer and asset reconciler for manually edited SwiftKey themes.
 * Repairs common hand-editing mistakes (BOM, comments, trailing commas, case-mismatched asset paths)
 * and records human-readable log lines explaining every fix or remaining error.
 */
final class ThemeJsonSanitizer {
    private static final Pattern CHAR_POS_PATTERN = Pattern.compile("character\\s+(\\d+)");

    static final class SanitizeResult {
        final String cleanedJson;
        final JSONObject parsed;
        final List<String> fixes;
        final List<String> warnings;
        final String errorMessage;

        SanitizeResult(String cleanedJson, JSONObject parsed, List<String> fixes,
                       List<String> warnings, String errorMessage) {
            this.cleanedJson = cleanedJson;
            this.parsed = parsed;
            this.fixes = fixes;
            this.warnings = warnings;
            this.errorMessage = errorMessage;
        }

        boolean isOk() {
            return parsed != null && errorMessage == null;
        }

        boolean hasNotes() {
            return !fixes.isEmpty() || !warnings.isEmpty();
        }
    }

    static final class AssetReconcileResult {
        final Map<String, byte[]> assets;
        final List<String> fixes;
        final List<String> warnings;

        AssetReconcileResult(Map<String, byte[]> assets, List<String> fixes, List<String> warnings) {
            this.assets = assets;
            this.fixes = fixes;
            this.warnings = warnings;
        }
    }

    private ThemeJsonSanitizer() {}

    static SanitizeResult sanitizeJson(String raw) {
        List<String> fixes = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) {
            return new SanitizeResult(null, null, fixes, warnings, "Файл пустой");
        }

        String text = raw;
        if (text.startsWith("\uFEFF")) {
            text = text.substring(1);
            fixes.add("Убрали служебный BOM-маркер в начале JSON");
        }

        CommentStripResult noComments = stripComments(text);
        if (noComments.removedCount > 0) {
            text = noComments.text;
            fixes.add("Убрали комментарии в JSON (" + noComments.removedCount + " шт.)");
        }

        CommaStripResult noCommas = stripTrailingCommas(text);
        if (noCommas.removedCount > 0) {
            text = noCommas.text;
            fixes.add("Убрали лишние запятые перед закрытием скобок (" + noCommas.removedCount + " шт.)");
        }

        try {
            JSONObject obj = new JSONObject(text);
            return new SanitizeResult(text, obj, fixes, warnings, null);
        } catch (JSONException e) {
            String detail = describeJsonError(text, e);
            return new SanitizeResult(text, null, fixes, warnings, detail);
        }
    }

    static AssetReconcileResult reconcileAssets(JSONObject styleRoot, Map<String, byte[]> rawAssets) {
        Map<String, byte[]> result = new LinkedHashMap<>();
        if (rawAssets != null) {
            result.putAll(rawAssets);
        }
        List<String> fixes = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        if (styleRoot == null) {
            return new AssetReconcileResult(result, fixes, warnings);
        }

        Map<String, String> lowerToKey = new LinkedHashMap<>();
        Map<String, String> basenameLowerToKey = new LinkedHashMap<>();
        for (String key : result.keySet()) {
            String norm = key.replace('\\', '/');
            lowerToKey.put(norm.toLowerCase(Locale.ROOT), key);
            int slash = norm.lastIndexOf('/');
            String base = (slash >= 0 ? norm.substring(slash + 1) : norm).toLowerCase(Locale.ROOT);
            if (!basenameLowerToKey.containsKey(base)) {
                basenameLowerToKey.put(base, key);
            }
        }

        List<String> remapped = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        JSONObject assetsObj = styleRoot.optJSONObject("assets");
        if (assetsObj != null) {
            for (Iterator<String> it = assetsObj.keys(); it.hasNext(); ) {
                JSONObject asset = assetsObj.optJSONObject(it.next());
                JSONObject resolutions = asset == null ? null : asset.optJSONObject("resolutions");
                if (resolutions == null) continue;
                for (Iterator<String> rIt = resolutions.keys(); rIt.hasNext(); ) {
                    JSONObject res = resolutions.optJSONObject(rIt.next());
                    if (res == null || !res.has("path")) continue;
                    String expected = res.optString("path", "").trim();
                    if (expected.isEmpty()) continue;
                    if (result.containsKey(expected)) continue;

                    String match = lowerToKey.get(expected.toLowerCase(Locale.ROOT));
                    if (match == null) {
                        int slash = expected.lastIndexOf('/');
                        String base = (slash >= 0 ? expected.substring(slash + 1) : expected).toLowerCase(Locale.ROOT);
                        match = basenameLowerToKey.get(base);
                    }
                    if (match != null && result.containsKey(match)) {
                        byte[] data = result.get(match);
                        result.put(expected, data);
                        remapped.add(match + " -> " + expected);
                    } else if (!missing.contains(expected)) {
                        missing.add(expected);
                    }
                }
            }
        }

        if (!remapped.isEmpty()) {
            String preview = joinPreview(remapped, 3);
            fixes.add("Подобрали файлы текстур без учёта регистра/папки (" + remapped.size() + " шт.): " + preview);
        }
        if (!missing.isEmpty() && rawAssets != null && !rawAssets.isEmpty()) {
            String preview = joinPreview(missing, 4);
            warnings.add("В архиве не найдены текстуры (" + missing.size() + " шт.): " + preview);
        }
        return new AssetReconcileResult(result, fixes, warnings);
    }

    static String formatLog(String themeName, List<String> fixes, List<String> warnings) {
        StringBuilder sb = new StringBuilder();
        sb.append("Тема «").append(themeName).append("» импортирована с автоисправлениями:\n\n");
        if (fixes != null && !fixes.isEmpty()) {
            sb.append("Что исправили автоматически:\n");
            for (String f : fixes) {
                sb.append("• ").append(f).append('\n');
            }
        }
        if (warnings != null && !warnings.isEmpty()) {
            if (fixes != null && !fixes.isEmpty()) sb.append('\n');
            sb.append("Предупреждения:\n");
            for (String w : warnings) {
                sb.append("• ").append(w).append('\n');
            }
        }
        return sb.toString().trim();
    }

    static String formatErrorLog(List<String> fixes, String errorMessage) {
        StringBuilder sb = new StringBuilder();
        sb.append("Не удалось разобрать JSON темы.\n\n");
        if (fixes != null && !fixes.isEmpty()) {
            sb.append("Попробовали исправить автоматически:\n");
            for (String f : fixes) {
                sb.append("• ").append(f).append('\n');
            }
            sb.append('\n');
        }
        sb.append("Причина ошибки:\n").append(errorMessage != null ? errorMessage : "Неизвестная ошибка JSON");
        return sb.toString().trim();
    }

    private static String joinPreview(List<String> items, int max) {
        StringBuilder sb = new StringBuilder();
        int limit = Math.min(items.size(), max);
        for (int i = 0; i < limit; i++) {
            if (i > 0) sb.append(", ");
            sb.append(items.get(i));
        }
        if (items.size() > max) {
            sb.append(" и ещё ").append(items.size() - max);
        }
        return sb.toString();
    }

    private static final class CommentStripResult {
        final String text;
        final int removedCount;

        CommentStripResult(String text, int removedCount) {
            this.text = text;
            this.removedCount = removedCount;
        }
    }

    private static CommentStripResult stripComments(String src) {
        StringBuilder out = new StringBuilder(src.length());
        boolean inString = false;
        boolean escaped = false;
        int removed = 0;
        int n = src.length();
        for (int i = 0; i < n; i++) {
            char c = src.charAt(i);
            if (inString) {
                out.append(c);
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }
            if (c == '"') {
                inString = true;
                out.append(c);
                continue;
            }
            if (c == '/' && i + 1 < n) {
                char next = src.charAt(i + 1);
                if (next == '/') {
                    removed++;
                    i += 2;
                    while (i < n && src.charAt(i) != '\n' && src.charAt(i) != '\r') {
                        i++;
                    }
                    if (i < n) out.append(src.charAt(i));
                    continue;
                } else if (next == '*') {
                    removed++;
                    i += 2;
                    while (i + 1 < n && !(src.charAt(i) == '*' && src.charAt(i + 1) == '/')) {
                        if (src.charAt(i) == '\n') out.append('\n');
                        i++;
                    }
                    i++;
                    continue;
                }
            }
            out.append(c);
        }
        return new CommentStripResult(out.toString(), removed);
    }

    private static final class CommaStripResult {
        final String text;
        final int removedCount;

        CommaStripResult(String text, int removedCount) {
            this.text = text;
            this.removedCount = removedCount;
        }
    }

    private static CommaStripResult stripTrailingCommas(String src) {
        StringBuilder out = new StringBuilder(src.length());
        boolean inString = false;
        boolean escaped = false;
        int removed = 0;
        int n = src.length();
        for (int i = 0; i < n; i++) {
            char c = src.charAt(i);
            if (inString) {
                out.append(c);
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }
            if (c == '"') {
                inString = true;
                out.append(c);
                continue;
            }
            if (c == ',') {
                int j = i + 1;
                while (j < n && Character.isWhitespace(src.charAt(j))) {
                    j++;
                }
                if (j < n && (src.charAt(j) == '}' || src.charAt(j) == ']')) {
                    removed++;
                    continue;
                }
            }
            out.append(c);
        }
        return new CommaStripResult(out.toString(), removed);
    }

    private static String describeJsonError(String text, JSONException e) {
        String msg = e.getMessage();
        if (msg == null) return "Синтаксическая ошибка JSON";
        Matcher m = CHAR_POS_PATTERN.matcher(msg);
        if (m.find()) {
            try {
                int pos = Integer.parseInt(m.group(1));
                int clamped = Math.max(0, Math.min(pos, text.length()));
                int line = 1;
                int col = 1;
                for (int i = 0; i < clamped; i++) {
                    if (text.charAt(i) == '\n') {
                        line++;
                        col = 1;
                    } else {
                        col++;
                    }
                }
                String shortMsg = msg.length() > 140 ? msg.substring(0, 140) + "..." : msg;
                return "Строка " + line + ", позиция " + col + ": " + shortMsg;
            } catch (NumberFormatException ignored) {
            }
        }
        return msg.length() > 160 ? msg.substring(0, 160) + "..." : msg;
    }
}
