package app.morphe.extension.swiftkey.mods.layout;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Community-inspired layout presets and JBak2 XML importer for Layout Studio.
 * Transforms operate in place on SwiftKey's decoded {@link SwiftKeyLayoutCodec.Layout}
 * so binary headers, flags, and key action tokens stay valid.
 */
public final class LayoutPresets {
    public enum Preset {
        ARROWS_TOP_RIGHT,
        COMPACT_CLASSIC_RU,
        LANDSCAPE_COMPACT,
        TERMINAL_CODE,
        TYPOGRAPHY_TEXT,
        PASSWORD_RU_EN
    }

    public static final class ApplyResult {
        public final int modifiedKeys;
        public final int modifiedRows;
        public final int parsedKeys;
        public final int skippedKeys;
        public final String sourceName;
        public final String summary;

        public ApplyResult(int modifiedKeys, int modifiedRows, String summary) {
            this(modifiedKeys, modifiedRows, 0, 0, null, summary);
        }

        public ApplyResult(
                int modifiedKeys,
                int modifiedRows,
                int parsedKeys,
                int skippedKeys,
                String sourceName,
                String summary
        ) {
            this.modifiedKeys = modifiedKeys;
            this.modifiedRows = modifiedRows;
            this.parsedKeys = parsedKeys;
            this.skippedKeys = skippedKeys;
            this.sourceName = sourceName;
            this.summary = summary;
        }
    }

    public static final class ZipXmlEntry {
        public final String name;
        public final byte[] bytes;

        public ZipXmlEntry(String name, byte[] bytes) {
            this.name = name;
            this.bytes = bytes;
        }
    }

    private static final Map<String, String> RU_TO_EN_KEY = new HashMap<>();
    static {
        String[] pairs = {
                "й", "q", "ц", "w", "у", "e", "к", "r", "е", "t", "н", "y", "г", "u", "ш", "i", "щ", "o", "з", "p", "х", "[", "ъ", "]",
                "ф", "a", "ы", "s", "в", "d", "а", "f", "п", "g", "р", "h", "о", "j", "л", "k", "д", "l", "ж", ";", "э", "'",
                "я", "z", "ч", "x", "с", "c", "м", "v", "и", "b", "т", "n", "ь", "m", "б", ",", "ю", "."
        };
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            RU_TO_EN_KEY.put(pairs[i], pairs[i + 1]);
        }
    }

    private static final String[] TERMINAL_BY_DIGIT = {
            "~`", "!", "@#", "$", "%^", "&", "*", "()", "_-", "+=", "{}[]|\\/:;<>"
    };

    private static final Pattern KEY_TAG = Pattern.compile("<Key\\b([^>]*)/?>", Pattern.CASE_INSENSITIVE);
    private static final Pattern ATTR = Pattern.compile("([a-zA-Z0-9_:]+)\\s*=\\s*\"([^\"]*)\"");

    private LayoutPresets() {}

    public static ApplyResult apply(SwiftKeyLayoutCodec.Layout layout, Preset preset) {
        if (layout == null || layout.rows.isEmpty()) {
            return new ApplyResult(0, 0, "empty");
        }
        switch (preset) {
            case ARROWS_TOP_RIGHT:
                return applyArrowsTopRight(layout);
            case COMPACT_CLASSIC_RU:
                return applyCompactClassicRu(layout);
            case LANDSCAPE_COMPACT:
                return applyLandscapeCompact(layout);
            case TERMINAL_CODE:
                return applyTerminalCode(layout);
            case TYPOGRAPHY_TEXT:
                return applyTypographyText(layout);
            case PASSWORD_RU_EN:
                return applyPasswordRuEn(layout);
            default:
                return new ApplyResult(0, 0, "unknown");
        }
    }

    private static boolean isArrowKey(SwiftKeyLayoutCodec.Key k) {
        if (k == null) return false;
        String label = k.label != null ? k.label.trim() : "";
        String labelLower = label.toLowerCase(Locale.ROOT);
        String action = k.action != null ? k.action.toLowerCase(Locale.ROOT) : "";
        String alt = k.altLabel != null ? k.altLabel.toLowerCase(Locale.ROOT) : "";
        String hint = k.hint != null ? k.hint.toLowerCase(Locale.ROOT) : "";
        return "<".equals(label) || ">".equals(label) || "◀".equals(label) || "▶".equals(label)
                || "←".equals(label) || "→".equals(label)
                || labelLower.contains("leftarrow") || labelLower.contains("rightarrow")
                || labelLower.contains("arrow_left") || labelLower.contains("arrow_right")
                || action.contains("cursor_left") || action.contains("cursor_right")
                || action.contains("arrow_left") || action.contains("arrow_right")
                || action.contains("leftarrow") || action.contains("rightarrow")
                || alt.contains("leftarrow") || alt.contains("rightarrow")
                || hint.contains("leftarrow") || hint.contains("rightarrow")
                || hint.contains("arrow_left") || hint.contains("arrow_right");
    }

    private static boolean isLeftArrowKey(SwiftKeyLayoutCodec.Key k) {
        if (k == null) return false;
        String lbl = k.label != null ? k.label.trim() : "";
        String lblLower = lbl.toLowerCase(Locale.ROOT);
        String act = k.action != null ? k.action.toLowerCase(Locale.ROOT) : "";
        String alt = k.altLabel != null ? k.altLabel.toLowerCase(Locale.ROOT) : "";
        String hint = k.hint != null ? k.hint.toLowerCase(Locale.ROOT) : "";
        return "<".equals(lbl) || "◀".equals(lbl) || "←".equals(lbl)
                || lblLower.contains("leftarrow") || lblLower.contains("arrow_left")
                || act.contains("left") || alt.contains("leftarrow")
                || hint.contains("leftarrow") || hint.contains("arrow_left");
    }

    private static boolean isRightArrowKey(SwiftKeyLayoutCodec.Key k) {
        if (k == null) return false;
        String lbl = k.label != null ? k.label.trim() : "";
        String lblLower = lbl.toLowerCase(Locale.ROOT);
        String act = k.action != null ? k.action.toLowerCase(Locale.ROOT) : "";
        String alt = k.altLabel != null ? k.altLabel.toLowerCase(Locale.ROOT) : "";
        String hint = k.hint != null ? k.hint.toLowerCase(Locale.ROOT) : "";
        return ">".equals(lbl) || "▶".equals(lbl) || "→".equals(lbl)
                || lblLower.contains("rightarrow") || lblLower.contains("arrow_right")
                || act.contains("right") || alt.contains("rightarrow")
                || hint.contains("rightarrow") || hint.contains("arrow_right");
    }

    private static ApplyResult applyArrowsTopRight(SwiftKeyLayoutCodec.Layout layout) {
        int removed = 0;
        int rowsTouched = 0;
        SwiftKeyLayoutCodec.Key sampleLeft = null;
        SwiftKeyLayoutCodec.Key sampleRight = null;

        for (int r = 1; r < layout.rows.size(); r++) {
            SwiftKeyLayoutCodec.Row row = layout.rows.get(r);
            boolean changed = false;
            for (int k = row.keys.size() - 1; k >= 0; k--) {
                SwiftKeyLayoutCodec.Key key = row.keys.get(k);
                if (isArrowKey(key)) {
                    if (sampleLeft == null && isLeftArrowKey(key)) {
                        sampleLeft = key.copy();
                    } else if (sampleRight == null && isRightArrowKey(key)) {
                        sampleRight = key.copy();
                    }
                    row.keys.remove(k);
                    removed++;
                    changed = true;
                }
            }
            if (changed) {
                row.normalizeWidths();
                rowsTouched++;
            }
        }

        SwiftKeyLayoutCodec.Row topRow = layout.rows.get(0);
        boolean hasLeft = false;
        boolean hasRight = false;
        for (SwiftKeyLayoutCodec.Key key : topRow.keys) {
            if (isArrowKey(key)) {
                if (isLeftArrowKey(key)) hasLeft = true;
                if (isRightArrowKey(key)) hasRight = true;
            }
        }

        int added = 0;
        if (!hasLeft) {
            SwiftKeyLayoutCodec.Key left = sampleLeft != null ? sampleLeft : makeSimpleKey("<", "arrow_left", 7.5);
            if (left.width < 5.0 || left.width > 12.0) left.width = 7.5;
            topRow.keys.add(left);
            added++;
        }
        if (!hasRight) {
            SwiftKeyLayoutCodec.Key right = sampleRight != null ? sampleRight : makeSimpleKey(">", "arrow_right", 7.5);
            if (right.width < 5.0 || right.width > 12.0) right.width = 7.5;
            topRow.keys.add(right);
            added++;
        }
        if (added > 0) {
            topRow.normalizeWidths();
            rowsTouched++;
        }
        return new ApplyResult(removed + added, rowsTouched,
                "arrows_top_right: removed=" + removed + ", added=" + added);
    }

    private static ApplyResult applyCompactClassicRu(SwiftKeyLayoutCodec.Layout layout) {
        int modifiedKeys = 0;
        int modifiedRows = 0;
        for (SwiftKeyLayoutCodec.Row row : layout.rows) {
            boolean rowChanged = false;
            for (int i = row.keys.size() - 1; i >= 0; i--) {
                SwiftKeyLayoutCodec.Key key = row.keys.get(i);
                if (isArrowKey(key)) {
                    row.keys.remove(i);
                    modifiedKeys++;
                    rowChanged = true;
                    continue;
                }
                String lbl = key.label != null ? key.label.trim().toLowerCase(Locale.ROOT) : "";
                if ("е".equals(lbl)) {
                    if (prependLongPress(key, "ё")) {
                        setHintSafe(key, "ё");
                        modifiedKeys++;
                        rowChanged = true;
                    }
                } else if ("ь".equals(lbl)) {
                    if (prependLongPress(key, "ъ")) {
                        setHintSafe(key, "ъ");
                        modifiedKeys++;
                        rowChanged = true;
                    }
                }
            }
            if (rowChanged) {
                row.normalizeWidths();
                modifiedRows++;
            }
        }
        return new ApplyResult(modifiedKeys, modifiedRows, "compact_classic_ru");
    }

    private static ApplyResult applyLandscapeCompact(SwiftKeyLayoutCodec.Layout layout) {
        int modifiedRows = 0;
        for (int r = 0; r < layout.rows.size(); r++) {
            SwiftKeyLayoutCodec.Row row = layout.rows.get(r);
            double target = (r == 0) ? 0.78 : 1.00;
            if (Math.abs(row.height - target) > 0.005) {
                row.height = target;
                modifiedRows++;
            }
        }
        return new ApplyResult(0, modifiedRows, "landscape_compact: top=0.78, rows=" + modifiedRows);
    }

    private static ApplyResult applyTerminalCode(SwiftKeyLayoutCodec.Layout layout) {
        int modifiedKeys = 0;
        int modifiedRows = 0;
        SwiftKeyLayoutCodec.Row top = layout.rows.get(0);
        boolean rowChanged = false;
        for (SwiftKeyLayoutCodec.Key key : top.keys) {
            String lbl = key.label != null ? key.label.trim() : "";
            int idx = -1;
            if (lbl.length() == 1 && lbl.charAt(0) >= '0' && lbl.charAt(0) <= '9') {
                idx = lbl.charAt(0) - '0';
            } else if ("-".equals(lbl) || "—".equals(lbl)) {
                idx = 10;
            }
            if (idx >= 0 && idx < TERMINAL_BY_DIGIT.length) {
                String syms = TERMINAL_BY_DIGIT[idx];
                boolean keyChanged = false;
                for (int i = syms.length() - 1; i >= 0; i--) {
                    keyChanged |= prependLongPress(key, String.valueOf(syms.charAt(i)));
                }
                if (keyChanged) {
                    setHintSafe(key, String.valueOf(syms.charAt(0)));
                    modifiedKeys++;
                    rowChanged = true;
                }
            }
        }
        if (rowChanged) modifiedRows++;
        return new ApplyResult(modifiedKeys, modifiedRows, "terminal_code");
    }

    private static ApplyResult applyTypographyText(SwiftKeyLayoutCodec.Layout layout) {
        int modifiedKeys = 0;
        int modifiedRows = 0;
        for (SwiftKeyLayoutCodec.Row row : layout.rows) {
            boolean rowChanged = false;
            for (SwiftKeyLayoutCodec.Key key : row.keys) {
                String lbl = key.label != null ? key.label.trim().toLowerCase(Locale.ROOT) : "";
                String add = null;
                String hint = null;
                if (".".equals(lbl)) { add = "…"; hint = "…"; }
                else if (",".equals(lbl)) { add = "«»„“"; hint = null; }
                else if ("-".equals(lbl) || "—".equals(lbl)) { add = "—–"; hint = "—"; }
                else if ("н".equals(lbl) || "n".equals(lbl)) { add = "№"; hint = "№"; }
                else if ("р".equals(lbl) || "r".equals(lbl)) { add = "₽®"; hint = "₽"; }
                else if ("е".equals(lbl) || "e".equals(lbl)) { add = "€"; hint = "ё".equals(key.hint) ? null : "€"; }
                else if ("с".equals(lbl) || "c".equals(lbl)) { add = "©"; hint = "©"; }
                else if ("§".equals(lbl) || "п".equals(lbl)) { add = "§±"; hint = "§"; }
                else if ("°".equals(lbl) || "о".equals(lbl)) { add = "°"; hint = "°"; }
                else if ("х".equals(lbl) || "x".equals(lbl)) { add = "×÷"; hint = "×"; }
                if (add != null) {
                    boolean changed = false;
                    for (int i = add.length() - 1; i >= 0; i--) {
                        changed |= prependLongPress(key, String.valueOf(add.charAt(i)));
                    }
                    if (changed) {
                        setHintSafe(key, hint);
                        modifiedKeys++;
                        rowChanged = true;
                    }
                }
            }
            if (rowChanged) modifiedRows++;
        }
        return new ApplyResult(modifiedKeys, modifiedRows, "typography_text");
    }

    private static ApplyResult applyPasswordRuEn(SwiftKeyLayoutCodec.Layout layout) {
        int modifiedKeys = 0;
        int modifiedRows = 0;
        for (SwiftKeyLayoutCodec.Row row : layout.rows) {
            boolean rowChanged = false;
            for (SwiftKeyLayoutCodec.Key key : row.keys) {
                String lbl = key.label != null ? key.label.trim().toLowerCase(Locale.ROOT) : "";
                String latin = RU_TO_EN_KEY.get(lbl);
                if (latin != null) {
                    setHintSafe(key, latin);
                    prependLongPress(key, latin);
                    modifiedKeys++;
                    rowChanged = true;
                }
            }
            if (rowChanged) modifiedRows++;
        }
        return new ApplyResult(modifiedKeys, modifiedRows, "password_ru_en");
    }

    /**
     * Lists all XML layout entries inside a ZIP archive (ignoring macOS metadata).
     */
    public static List<ZipXmlEntry> listZipXmlEntries(byte[] raw) {
        List<ZipXmlEntry> entries = new ArrayList<>();
        if (!isZip(raw)) return entries;
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(raw))) {
            ZipEntry e;
            while ((e = zis.getNextEntry()) != null) {
                String name = e.getName();
                if (e.isDirectory() || name == null) continue;
                String lower = name.toLowerCase(Locale.ROOT);
                if (lower.startsWith("__macosx/") || !lower.endsWith(".xml")) continue;
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = zis.read(buf)) > 0) {
                    if (out.size() + n > 1024 * 1024) break;
                    out.write(buf, 0, n);
                }
                entries.add(new ZipXmlEntry(name, out.toByteArray()));
                if (entries.size() >= 64) break;
            }
        } catch (Exception ignored) {
            return entries;
        }
        return entries;
    }

    public static boolean isZip(byte[] raw) {
        return raw != null && raw.length >= 4
                && raw[0] == 'P' && raw[1] == 'K' && raw[2] == 3 && raw[3] == 4;
    }

    /**
     * Parses a JBak2 XML layout (or first XML inside a ZIP archive) and overlays
     * matching key popups/hints onto the current SwiftKey layout.
     */
    public static ApplyResult importJbak2IntoLayout(SwiftKeyLayoutCodec.Layout target, byte[] bytes) {
        return importJbak2IntoLayout(target, bytes, null);
    }

    public static ApplyResult importJbak2IntoLayout(
            SwiftKeyLayoutCodec.Layout target,
            byte[] bytes,
            String sourceName
    ) {
        if (target == null || bytes == null || bytes.length == 0) {
            return new ApplyResult(0, 0, 0, 0, sourceName, "empty");
        }
        byte[] xmlBytes = bytes;
        String resolvedName = sourceName;
        if (isZip(bytes)) {
            List<ZipXmlEntry> entries = listZipXmlEntries(bytes);
            if (entries.isEmpty()) {
                throw new IllegalArgumentException("No .xml layout found in ZIP");
            }
            ZipXmlEntry chosen = entries.get(0);
            xmlBytes = chosen.bytes;
            resolvedName = chosen.name;
        }
        String xml = decodeXmlBytes(xmlBytes);
        if (xml == null || xml.isEmpty()) {
            throw new IllegalArgumentException("Empty JBak2 XML");
        }
        ParsedJbak2 parsed = parseJbak2KeySpecs(xml);
        if (parsed.byLabel.isEmpty()) {
            throw new IllegalArgumentException("No usable <Key> entries found in JBak2 XML");
        }

        int matched = 0;
        int rowsTouched = 0;
        for (SwiftKeyLayoutCodec.Row row : target.rows) {
            boolean rowChanged = false;
            for (SwiftKeyLayoutCodec.Key key : row.keys) {
                String lbl = key.label != null ? key.label.trim().toLowerCase(Locale.ROOT) : "";
                String[] spec = parsed.byLabel.get(lbl);
                if (spec == null) continue;
                String hint = spec[0];
                String popup = spec[1];
                boolean keyChanged = false;
                if (hint != null && !hint.isEmpty()) {
                    String prevHint = key.hint;
                    setHintSafe(key, hint);
                    if (key.hint != null && !key.hint.equals(prevHint)) keyChanged = true;
                }
                if (popup != null && !popup.isEmpty()) {
                    for (String ch : splitCodePointsReverse(popup)) {
                        if (!ch.isEmpty()) keyChanged |= prependLongPress(key, ch);
                    }
                }
                if (keyChanged) {
                    matched++;
                    rowChanged = true;
                }
            }
            if (rowChanged) rowsTouched++;
        }
        return new ApplyResult(matched, rowsTouched, parsed.totalParsed, parsed.skipped, resolvedName,
                "jbak2_import: parsed=" + parsed.totalParsed + ", matched=" + matched + ", skipped=" + parsed.skipped);
    }

    public static boolean looksLikeJbak2OrZip(byte[] raw) {
        if (raw == null || raw.length < 4) return false;
        if (isZip(raw)) return true;
        String head = decodeXmlBytes(raw).trim();
        return head.startsWith("<?xml") || head.startsWith("<Keyboard") || head.contains("<Key ");
    }

    static String decodeXmlBytes(byte[] raw) {
        if (raw == null || raw.length == 0) return "";
        int offset = 0;
        // Strip UTF-8 BOM
        if (raw.length >= 3 && (raw[0] & 0xFF) == 0xEF && (raw[1] & 0xFF) == 0xBB && (raw[2] & 0xFF) == 0xBF) {
            offset = 3;
        }
        String asciiHead = new String(raw, offset, Math.min(raw.length - offset, 256), StandardCharsets.ISO_8859_1);
        Matcher em = Pattern.compile("encoding\\s*=\\s*[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE).matcher(asciiHead);
        if (em.find()) {
            String enc = em.group(1).trim().toLowerCase(Locale.ROOT);
            if (enc.contains("1251") || enc.contains("cp1251")) {
                return new String(raw, offset, raw.length - offset, java.nio.charset.Charset.forName("windows-1251"));
            }
        }
        String utf8 = new String(raw, offset, raw.length - offset, StandardCharsets.UTF_8);
        // If replacement chars appear, fall back to windows-1251 (common in older Russian 4PDA JBak2 XMLs)
        if (utf8.indexOf('\uFFFD') >= 0) {
            return new String(raw, offset, raw.length - offset, java.nio.charset.Charset.forName("windows-1251"));
        }
        return utf8;
    }

    private static final class ParsedJbak2 {
        final Map<String, String[]> byLabel;
        final int totalParsed;
        final int skipped;

        ParsedJbak2(Map<String, String[]> byLabel, int totalParsed, int skipped) {
            this.byLabel = byLabel;
            this.totalParsed = totalParsed;
            this.skipped = skipped;
        }
    }

    private static ParsedJbak2 parseJbak2KeySpecs(String xml) {
        Map<String, String[]> map = new HashMap<>();
        int totalParsed = 0;
        int skipped = 0;
        Matcher km = KEY_TAG.matcher(xml);
        while (km.find()) {
            totalParsed++;
            String attrs = km.group(1);
            String label = null;
            String smallLabel = null;
            String popup = null;
            String codes = null;
            String longCode = null;
            Matcher am = ATTR.matcher(attrs);
            while (am.find()) {
                String k = am.group(1);
                String v = unescapeXml(am.group(2));
                if (k.endsWith("keyLabel")) label = v;
                else if (k.endsWith("smallLabel")) smallLabel = v;
                else if (k.endsWith("popupCharacters") || k.endsWith("popupChars")) popup = v;
                else if (k.endsWith("codes")) codes = v;
                else if (k.endsWith("longCode")) longCode = v;
            }
            if ((label == null || label.trim().isEmpty()) && codes != null) {
                label = decodeSinglePrintableCode(codes);
            }
            if (label == null || label.trim().isEmpty()) {
                skipped++;
                continue;
            }
            // Ignore JBak2 boolean smallLabel="true"/"false" flags
            String hint = null;
            if (smallLabel != null) {
                String sl = smallLabel.trim();
                if (!"true".equalsIgnoreCase(sl) && !"false".equalsIgnoreCase(sl) && !sl.isEmpty()) {
                    hint = sl;
                }
            }
            // JBak2 often encodes "primary\nhint" in keyLabel
            String primary = label;
            if (label.contains("\\n")) {
                String[] parts = label.split("\\\\n", 2);
                primary = parts[0].trim();
                if (hint == null && parts[1] != null && !parts[1].trim().isEmpty()) {
                    hint = parts[1].trim();
                }
            } else if (label.contains("\n")) {
                String[] parts = label.split("\\n", 2);
                primary = parts[0].trim();
                if (hint == null && parts[1] != null && !parts[1].trim().isEmpty()) {
                    hint = parts[1].trim();
                }
            }
            primary = primary.trim().toLowerCase(Locale.ROOT);
            if (primary.isEmpty()) {
                skipped++;
                continue;
            }
            StringBuilder combinedPopup = new StringBuilder();
            if (longCode != null && !longCode.trim().isEmpty()) {
                String lc = decodeSinglePrintableCode(longCode);
                if (lc != null && !lc.isEmpty()) combinedPopup.append(lc);
            }
            if (popup != null && !popup.trim().isEmpty()) {
                for (String ch : splitCodePoints(popup.trim())) {
                    if (!ch.trim().isEmpty()) combinedPopup.append(ch);
                }
            }
            String finalPopup = combinedPopup.toString();
            if ((hint != null && !hint.isEmpty()) || !finalPopup.isEmpty()) {
                map.put(primary, new String[]{hint != null ? hint : "", finalPopup});
            } else {
                skipped++;
            }
        }
        return new ParsedJbak2(map, totalParsed, skipped);
    }

    private static String decodeSinglePrintableCode(String rawCodes) {
        if (rawCodes == null || rawCodes.trim().isEmpty()) return null;
        String first = rawCodes.trim().split("[,\\s]+", 2)[0];
        try {
            int code = Integer.parseInt(first);
            if (code >= 32 && code <= 0x10FFFF) {
                return new String(Character.toChars(code));
            }
            return null;
        } catch (NumberFormatException ignored) {
            return first.length() == 1 ? first : null;
        }
    }

    private static List<String> splitCodePointsReverse(String s) {
        List<String> list = splitCodePoints(s);
        List<String> rev = new ArrayList<>(list.size());
        for (int i = list.size() - 1; i >= 0; i--) rev.add(list.get(i));
        return rev;
    }

    private static String unescapeXml(String s) {
        String out = s.replace("&quot;", "\"")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&#10;", "\n")
                .replace("&#x0a;", "\n")
                .replace("&#x0A;", "\n")
                .replace("&amp;", "&");
        return out;
    }

    private static void setHintSafe(SwiftKeyLayoutCodec.Key key, String newHint) {
        if (key == null || newHint == null || newHint.isEmpty()) return;
        String current = key.hint != null ? key.hint.trim() : "";
        if (current.startsWith("icon_")) return;
        key.hint = newHint;
    }

    private static boolean prependLongPress(SwiftKeyLayoutCodec.Key key, String token) {
        if (token == null || token.isEmpty()) return false;
        String current = key.longPress != null ? key.longPress : "";
        Set<String> items = new LinkedHashSet<>();
        items.add(token);
        if (!current.isEmpty()) {
            for (String ch : splitCodePoints(current)) {
                if (!ch.isEmpty()) items.add(ch);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (String item : items) sb.append(item);
        String next = sb.toString();
        if (next.equals(current)) return false;
        key.longPress = next;
        return true;
    }

    public static List<String> buildDiffLines(
            SwiftKeyLayoutCodec.Layout before,
            SwiftKeyLayoutCodec.Layout after,
            boolean ru
    ) {
        List<String> lines = new ArrayList<>();
        if (before == null || after == null) return lines;
        int rowCount = Math.min(before.rows.size(), after.rows.size());
        for (int r = 0; r < rowCount; r++) {
            List<SwiftKeyLayoutCodec.Key> bKeys = before.rows.get(r).keys;
            List<SwiftKeyLayoutCodec.Key> aKeys = after.rows.get(r).keys;
            List<String> rowChanges = new ArrayList<>();

            double bH = before.rows.get(r).height;
            double aH = after.rows.get(r).height;
            if (Math.abs(bH - aH) > 0.005) {
                rowChanges.add(String.format(
                        Locale.ROOT,
                        ru ? "высота ряда: %.2f → %.2f" : "row height: %.2f → %.2f",
                        bH, aH
                ));
            }

            // Track added/removed labels
            List<String> removed = new ArrayList<>();
            List<String> added = new ArrayList<>();
            Map<String, SwiftKeyLayoutCodec.Key> aByLabel = new HashMap<>();
            Map<String, SwiftKeyLayoutCodec.Key> bByLabel = new HashMap<>();
            for (SwiftKeyLayoutCodec.Key k : aKeys) {
                String lbl = displayKeyLabel(k);
                aByLabel.putIfAbsent(lbl, k);
            }
            for (SwiftKeyLayoutCodec.Key k : bKeys) {
                String lbl = displayKeyLabel(k);
                bByLabel.putIfAbsent(lbl, k);
                if (!aByLabel.containsKey(lbl)) removed.add(lbl);
            }
            for (SwiftKeyLayoutCodec.Key k : aKeys) {
                String lbl = displayKeyLabel(k);
                if (!bByLabel.containsKey(lbl)) added.add(lbl);
            }
            if (!removed.isEmpty()) {
                rowChanges.add((ru ? "удалены: " : "removed: ") + joinLimited(removed, 8));
            }
            if (!added.isEmpty()) {
                rowChanges.add((ru ? "добавлены: " : "added: ") + joinLimited(added, 8));
            }

            // Track hint and long-press popup diffs on keys present in both rows
            Set<String> seen = new LinkedHashSet<>();
            for (SwiftKeyLayoutCodec.Key a : aKeys) {
                String lbl = displayKeyLabel(a);
                if (!seen.add(lbl)) continue;
                SwiftKeyLayoutCodec.Key b = bByLabel.get(lbl);
                if (b == null) continue;
                String bh = b.hint != null ? b.hint : "";
                String ah = a.hint != null ? a.hint : "";
                String bp = b.longPress != null ? b.longPress : "";
                String ap = a.longPress != null ? a.longPress : "";
                if (bh.equals(ah) && bp.equals(ap)) continue;

                StringBuilder kb = new StringBuilder(lbl);
                kb.append(": ");
                List<String> parts = new ArrayList<>();
                if (!bh.equals(ah)) {
                    parts.add((ru ? "подск. " : "hint ")
                            + (bh.isEmpty() ? "—" : bh) + " → " + (ah.isEmpty() ? "—" : ah));
                }
                if (!bp.equals(ap)) {
                    Set<String> addedPopups = new LinkedHashSet<>(splitCodePoints(ap));
                    addedPopups.removeAll(splitCodePoints(bp));
                    if (!addedPopups.isEmpty()) {
                        parts.add((ru ? "удержание +" : "hold +") + joinLimited(new ArrayList<>(addedPopups), 8));
                    } else {
                        parts.add(ru ? "удержание изменено" : "hold updated");
                    }
                }
                for (int i = 0; i < parts.size(); i++) {
                    if (i > 0) kb.append(", ");
                    kb.append(parts.get(i));
                }
                rowChanges.add(kb.toString());
            }

            if (!rowChanges.isEmpty()) {
                StringBuilder rb = new StringBuilder();
                rb.append(ru ? "Ряд " : "Row ").append(r + 1).append(":\n");
                for (String ch : rowChanges) {
                    rb.append("  • ").append(ch).append('\n');
                }
                lines.add(rb.toString().trim());
            }
        }
        return lines;
    }

    private static String displayKeyLabel(SwiftKeyLayoutCodec.Key k) {
        if (k == null) return "?";
        String lbl = k.label != null ? k.label.trim() : "";
        if (!lbl.isEmpty()) return lbl;
        String act = k.action != null ? k.action.trim() : "";
        return act.isEmpty() ? "␣" : act;
    }

    private static String joinLimited(List<String> items, int max) {
        StringBuilder sb = new StringBuilder();
        int n = Math.min(items.size(), max);
        for (int i = 0; i < n; i++) {
            if (i > 0) sb.append(' ');
            sb.append(items.get(i));
        }
        if (items.size() > max) sb.append(" …");
        return sb.toString();
    }

    private static List<String> splitCodePoints(String s) {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            out.add(new String(Character.toChars(cp)));
            i += Character.charCount(cp);
        }
        return out;
    }

    private static SwiftKeyLayoutCodec.Key makeSimpleKey(String label, String action, double width) {
        return new SwiftKeyLayoutCodec.Key(
                null,
                action,
                null,
                "",
                label,
                "",
                width,
                (byte) 0,
                null,
                null
        );
    }
}
