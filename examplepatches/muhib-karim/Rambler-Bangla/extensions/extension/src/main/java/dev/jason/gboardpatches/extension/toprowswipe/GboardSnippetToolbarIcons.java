package dev.jason.gboardpatches.extension.toprowswipe;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.*;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.util.DisplayMetrics;
import java.text.BreakIterator;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;

/** Language-independent toolbar icon renderer for pinned Snippets & Scripts actions. */
public final class GboardSnippetToolbarIcons {
    public static final String ACTION_TOKEN_PREFIX = "custom_action_";
    public static final String ICON_AUTO = "auto", ICON_TEXT = "text", ICON_SPARKLE = "sparkle", ICON_CHECK = "check";
    public static final String ICON_EDIT = "edit", ICON_TRANSLATE = "translate", ICON_EXPAND = "expand", ICON_COMPRESS = "compress";
    public static final String ICON_SMILE = "smile", ICON_BOLT = "bolt", ICON_CODE = "code", ICON_CHAT = "chat";
    public static final String ICON_CLIPBOARD = "clipboard", ICON_SEARCH = "search", ICON_STAR = "star", ICON_SEND = "send", ICON_TAG = "tag";
    public static final int MAX_CUSTOM_BADGE_GRAPHEMES = 32, MAX_BADGE_LINES = 4;
    private static final int MAX_RENDER_SIZE_PX = 512;
    private static final float ICON_SIZE_DP = 24f, VIEWPORT_24 = 24f;

    private static final Map<String, String> PRESET_PATHS;
    private static final Map<String, Path> PARSED_PRESET_PATHS = new ConcurrentHashMap<>();
    private static final List<String> PRESET_IDS;

    static {
        String[] entries = {
                ICON_SPARKLE, "M19 9l1.25-2.75L23 5l-2.75-1.25L19 1l-1.25 2.75L15 5l2.75 1.25L19 9zm-7.5.5L9 4 6.5 9.5 1 12l5.5 2.5L9 20l2.5-5.5L17 12l-5.5-2.5zM19 15l-1.25 2.75L15 19l2.75 1.25L19 23l1.25-2.75L23 19l-2.75-1.25L19 15z",
                ICON_CHECK, "M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z",
                ICON_EDIT, "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z",
                ICON_TRANSLATE, "M12.87 15.07l-2.54-2.51.03-.03A17.52 17.52 0 0 0 14.07 6H17V4h-7V2H8v2H1v2h11.17C11.5 7.92 10.44 9.75 9 11.35 8.07 10.32 7.3 9.19 6.69 8h-2c.73 1.63 1.73 3.17 2.98 4.56l-5.09 5.02L4 19l5-5 3.11 3.11.76-2.04zM18.5 10h-2L12 22h2l1.12-3h4.75L21 22h2l-4.5-12zm-2.62 7l1.62-4.33L19.12 17h-3.24z",
                ICON_EXPAND, "M12 5.83L15.17 9l1.41-1.41L12 3 7.41 7.59 8.83 9 12 5.83zm0 12.34L8.83 15l-1.41 1.41L12 21l4.59-4.59L15.17 15 12 18.17z",
                ICON_COMPRESS, "M7.41 18.59L8.83 20 12 16.83 15.17 20l1.41-1.41L12 14l-4.59 4.59zM16.59 5.41L15.17 4 12 7.17 8.83 4 7.41 5.41 12 10l4.59-4.59z",
                ICON_SMILE, "M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zM12 20c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm3.5-9c.83 0 1.5-.67 1.5-1.5S16.33 8 15.5 8 14 8.67 14 9.5s.67 1.5 1.5 1.5zm-7 0c.83 0 1.5-.67 1.5-1.5S9.33 8 8.5 8 7 8.67 7 9.5 7.67 11 8.5 11zm3.5 6.5c2.33 0 4.31-1.46 5.11-3.5H6.89c.8 2.04 2.78 3.5 5.11 3.5z",
                ICON_BOLT, "M11 21h-1l1-7H7.5c-.88 0-.33-.75-.31-.78C8.48 10.94 10.42 7.54 13.01 3h1l-1 7h3.51c.4 0 .62.19.4.66C12.97 17.55 11 21 11 21z",
                ICON_CODE, "M9.4 16.6L4.8 12l4.6-4.6L8 6l-6 6 6 6 1.4-1.4zm5.2 0l4.6-4.6-4.6-4.6L16 6l6 6-6 6-1.4-1.4z",
                ICON_CHAT, "M20 2H4c-1.1 0-2 .9-2 2v18l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm0 14H6l-2 2V4h16v12z",
                ICON_CLIPBOARD, "M19 2h-4.18C14.4.84 13.3 0 12 0S9.6.84 9.18 2H5c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm-7 0c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zm7 18H5V4h2v3h10V4h2v16z",
                ICON_SEARCH, "M9.5,3a6.5,6.5 0,1 0,4.03 11.6L19,20.07 20.07,19l-5.47,-5.47A6.5,6.5 0,0 0,9.5 3zM5,9.5a4.5,4.5 0,1 1,9 0,4.5 4.5,0 0,1 -9,0z",
                ICON_STAR, "M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z",
                ICON_SEND, "M2.01 21L23 12 2.01 3 2 10l15 2-15 2z",
                ICON_TAG, "M21.41 11.58l-9-9C12.05 2.22 11.55 2 11 2H4c-1.1 0-2 .9-2 2v7c0 .55.22 1.05.59 1.42l9 9c.36.36.86.58 1.41.58s1.05-.22 1.41-.59l7-7c.37-.36.59-.86.59-1.41s-.23-1.06-.59-1.42zM5.5 7C4.67 7 4 6.33 4 5.5S4.67 4 5.5 4 7 4.67 7 5.5 6.33 7 5.5 7z"
        };
        Map<String, String> p = new LinkedHashMap<>();
        for (int i = 0; i < entries.length; i += 2) p.put(entries[i], entries[i + 1]);
        PRESET_PATHS = Collections.unmodifiableMap(p);
        List<String> ids = new ArrayList<>(p.size() + 2);
        ids.add(ICON_AUTO); ids.add(ICON_TEXT); ids.addAll(p.keySet());
        PRESET_IDS = Collections.unmodifiableList(ids);
    }

    private GboardSnippetToolbarIcons() {}

    public static String actionTokenForId(String id) {
        String t = id != null ? id.trim() : "";
        return t.isEmpty() ? null : ACTION_TOKEN_PREFIX + t;
    }

    public static boolean isActionToken(String token) { return actionIdFromToken(token) != null; }

    public static String actionIdFromToken(String token) {
        if (token == null || !token.startsWith(ACTION_TOKEN_PREFIX) || token.length() <= ACTION_TOKEN_PREFIX.length()) return null;
        String t = token.substring(ACTION_TOKEN_PREFIX.length()).trim();
        return t.isEmpty() ? null : t;
    }

    public static List<String> allPresetIds() { return PRESET_IDS; }

    public static boolean isTextBadgePreset(String preset) {
        String n = sanitizeIconPreset(preset);
        return ICON_AUTO.equals(n) || ICON_TEXT.equals(n);
    }

    public static String sanitizeIconPreset(String preset) {
        if (preset == null) return ICON_AUTO;
        String n = preset.trim().toLowerCase(Locale.ROOT);
        return (ICON_TEXT.equals(n) || PRESET_PATHS.containsKey(n)) ? n : ICON_AUTO;
    }

    public static String sanitizeCustomBadgeLabel(String rawLabel) {
        if (rawLabel == null) return "";
        String norm = rawLabel.replace("\r\n", "\n").replace('\r', '\n').replace("\\n", "\n");
        if (norm.trim().isEmpty()) return "";
        StringBuilder out = new StringBuilder();
        int totalGraphemes = 0, lineCount = 0, lineStart = 0, len = norm.length();
        while (lineStart <= len && lineCount < MAX_BADGE_LINES && totalGraphemes < MAX_CUSTOM_BADGE_GRAPHEMES) {
            int lineEnd = norm.indexOf('\n', lineStart);
            if (lineEnd < 0) lineEnd = len;
            String trimmedLine = norm.substring(lineStart, lineEnd).trim();
            lineStart = lineEnd + 1;
            if (trimmedLine.isEmpty()) continue;
            StringBuilder cleanLine = new StringBuilder(); boolean pendingSpace = false;
            for (String c : splitGraphemeClusters(trimmedLine)) {
                if (totalGraphemes >= MAX_CUSTOM_BADGE_GRAPHEMES) break;
                if ("\u200D".equals(c)) { if (endsWithLetterOrMark(cleanLine)) cleanLine.append(c); continue; }
                if (isEmojiOrPictographCluster(c)) continue;
                if (isWhitespaceCluster(c)) { if (cleanLine.length() > 0) pendingSpace = true; continue; }
                if (pendingSpace) { cleanLine.append(' '); pendingSpace = false; }
                cleanLine.append(c); totalGraphemes++;
            }
            String lineText = cleanLine.toString().trim();
            if (!lineText.isEmpty()) { if (out.length() > 0) out.append('\n'); out.append(lineText); lineCount++; }
        }
        return out.toString();
    }

    public static String deriveBadgeText(String customLabel, String displayText) {
        String custom = sanitizeCustomBadgeLabel(customLabel);
        if (!custom.isEmpty()) return custom;
        if (displayText == null || displayText.trim().isEmpty()) return "";
        List<String> tokens = extractReadableTokens(displayText);
        if (tokens.isEmpty()) return "";
        List<String> c1 = splitGraphemeClusters(tokens.get(0));
        if (c1.isEmpty()) return "";
        if (isCjkOrHangulCluster(c1.get(0)) || isComplexNonLatinCluster(c1.get(0))) return joinClusters(c1, Math.min(2, c1.size()));
        if (tokens.size() >= 2) {
            List<String> c2 = splitGraphemeClusters(tokens.get(1));
            if (!c2.isEmpty() && !isCjkOrHangulCluster(c2.get(0)) && !isComplexNonLatinCluster(c2.get(0))) {
                return (c1.get(0) + c2.get(0)).toUpperCase(Locale.ROOT);
            }
        }
        return c1.size() <= 3 ? tokens.get(0) : c1.get(0).toUpperCase(Locale.ROOT) + c1.get(1).toLowerCase(Locale.ROOT);
    }

    public static Icon createIcon(Context ctx, String preset, String customLabel, String displayText, boolean isJs) {
        Bitmap b = renderFromContext(ctx, preset, customLabel, displayText, isJs, Color.WHITE);
        return b == null ? null : Icon.createWithBitmap(b);
    }

    public static Drawable createPreviewDrawable(Context ctx, String preset, String customLabel, String displayText, boolean isJs, int tint) {
        Bitmap b = renderFromContext(ctx, preset, customLabel, displayText, isJs, tint);
        return (b == null || ctx == null) ? null : new BitmapDrawable(ctx.getResources(), b);
    }

    private static Bitmap renderFromContext(Context context, String preset, String customLabel, String displayText, boolean isJs, int tint) {
        if (context == null) return null;
        try {
            Resources res = context.getResources(); DisplayMetrics dm = res != null ? res.getDisplayMetrics() : null;
            float density = safeDensity(dm != null ? dm.density : 1f);
            return renderBitmap(preset, customLabel, displayText, isJs, clampSizePx(Math.round(ICON_SIZE_DP * density)),
                    density, dm != null ? dm.densityDpi : 0, tint);
        } catch (Throwable ignored) { return null; }
    }

    public static Bitmap renderBitmap(String iconPreset, String customLabel, String displayText,
            boolean isJavaScript, int sizePx, float density, int densityDpi, int color) {
        if (sizePx <= 0) return null;
        try {
            int sz = clampSizePx(sizePx); String preset = sanitizeIconPreset(iconPreset);
            if (!isTextBadgePreset(preset)) {
                Bitmap v = renderVectorBitmap(preset, PRESET_PATHS.get(preset), sz, densityDpi, color);
                if (v != null) return v;
            }
            String badge = deriveBadgeText(customLabel, displayText);
            if (!badge.isEmpty()) return renderTextBadgeBitmap(badge, ICON_AUTO.equals(preset), sz, safeDensity(density), densityDpi, color);
            String fb = isJavaScript ? ICON_SPARKLE : ICON_BOLT;
            return renderVectorBitmap(fb, PRESET_PATHS.get(fb), sz, densityDpi, color);
        } catch (Throwable ignored) { return null; }
    }

    private static float safeDensity(float d) { return Float.isFinite(d) && d > 0f ? Math.min(d, 16f) : 1f; }
    private static int clampSizePx(int sizePx) { return Math.max(1, Math.min(sizePx, MAX_RENDER_SIZE_PX)); }

    private static Bitmap renderVectorBitmap(String key, String pathData, int sizePx, int densityDpi, int color) {
        if (pathData == null || pathData.isEmpty()) return null;
        try {
            Path src = key != null ? PARSED_PRESET_PATHS.get(key) : null;
            if (src == null) { src = GboardPatchesIcons.parsePathData(pathData); if (key != null && src != null) PARSED_PRESET_PATHS.putIfAbsent(key, src); }
            if (src == null) return null;
            float pad = sizePx * 0.08f;
            return renderPathToBitmap(src, sizePx, (sizePx - pad * 2f) / VIEWPORT_24, pad, densityDpi, color);
        } catch (Throwable ignored) { return null; }
    }

    static Bitmap renderPathToBitmap(Path source, int sizePx, float scale, float offset, int densityDpi, int color) {
        if (source == null) return null;
        Path scaled = new Path(); Matrix m = new Matrix(); m.setScale(scale, scale);
        if (offset != 0f) m.postTranslate(offset, offset);
        source.transform(m, scaled);
        Bitmap bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        if (densityDpi > 0) bitmap.setDensity(densityDpi);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); p.setStyle(Paint.Style.FILL); p.setColor(color);
        new Canvas(bitmap).drawPath(scaled, p);
        return bitmap;
    }

    private static Bitmap renderTextBadgeBitmap(String badge, boolean withBorder, int sizePx, float density, int densityDpi, int color) {
        try {
            Bitmap bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
            if (densityDpi > 0) bitmap.setDensity(densityDpi);
            Canvas canvas = new Canvas(bitmap);
            float d = safeDensity(density), innerW, innerH;
            if (withBorder) {
                float sw = Math.max(1.25f, Math.min(sizePx * 0.085f, 1.6f * d)), inset = sw * 0.5f + Math.max(1f, sizePx * 0.06f);
                RectF frame = new RectF(inset, inset, sizePx - inset, sizePx - inset);
                if (frame.left < frame.right && frame.top < frame.bottom) {
                    Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG); bp.setStyle(Paint.Style.STROKE); bp.setStrokeWidth(sw); bp.setColor(color);
                    canvas.drawRoundRect(frame, Math.max(2f, sizePx * 0.22f), Math.max(2f, sizePx * 0.22f), bp);
                    innerW = Math.max(1f, frame.width() - (sw * 2.2f) - (sizePx * 0.08f));
                    innerH = Math.max(1f, frame.height() - (sw * 2.0f) - (sizePx * 0.10f));
                } else { innerW = Math.max(1f, sizePx * 0.8f); innerH = innerW; }
            } else { innerW = Math.max(1f, sizePx * 0.94f); innerH = Math.max(1f, sizePx * 0.92f); }

            List<String> lines = new ArrayList<>();
            for (String l : badge.split("\n", -1)) { String t = l.trim(); if (!t.isEmpty()) lines.add(t); }
            if (lines.isEmpty()) return bitmap;

            Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
            tp.setColor(color); tp.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)); tp.setTextAlign(Paint.Align.CENTER);
            int n = lines.size();
            float minSz = Math.max(2f, sizePx * 0.09f), step = Math.max(0.35f, sizePx * 0.02f);
            float ts = Math.max(minSz, (innerH / n) * (n == 1 ? 0.86f : 0.90f));
            Rect[] bounds = new Rect[n]; for (int i = 0; i < n; i++) bounds[i] = new Rect();
            float[] heights = new float[n]; float totalH = 0f, lineGap = 0f;

            while (true) {
                tp.setTextSize(ts); lineGap = n > 1 ? Math.max(1f, ts * 0.12f) : 0f;
                float maxW = 0f; totalH = 0f;
                for (int i = 0; i < n; i++) {
                    String line = lines.get(i); float m = tp.measureText(line); tp.getTextBounds(line, 0, line.length(), bounds[i]);
                    maxW = Math.max(maxW, Math.max(m, bounds[i].width()));
                    heights[i] = bounds[i].height() > 0 ? bounds[i].height() : ts;
                    totalH += heights[i] + (i > 0 ? lineGap : 0f);
                }
                if ((maxW <= innerW && totalH <= innerH) || ts <= minSz) break;
                ts = Math.max(minSz, ts - step);
            }

            float cx = sizePx * 0.5f, cy = (sizePx - totalH) * 0.5f;
            for (int i = 0; i < n; i++) {
                float lcy = cy + (heights[i] * 0.5f);
                float baseY = bounds[i].height() > 0 ? lcy - bounds[i].exactCenterY()
                        : lcy - ((tp.getFontMetrics().ascent + tp.getFontMetrics().descent) * 0.5f);
                canvas.drawText(lines.get(i), cx, baseY, tp);
                cy += heights[i] + lineGap;
            }
            return bitmap;
        } catch (Throwable ignored) { return null; }
    }

    private static List<String> extractReadableTokens(String text) {
        List<String> tokens = new ArrayList<>(); StringBuilder cur = new StringBuilder();
        for (String c : splitGraphemeClusters(text)) {
            if ("\u200D".equals(c)) { if (endsWithLetterOrMark(cur)) cur.append(c); continue; }
            if (isReadableTokenCluster(c)) cur.append(c);
            else if (cur.length() > 0) { tokens.add(cur.toString()); cur.setLength(0); }
        }
        if (cur.length() > 0) tokens.add(cur.toString());
        return tokens;
    }

    static List<String> splitGraphemeClusters(String text) {
        List<String> clusters = new ArrayList<>();
        if (text == null || text.isEmpty()) return clusters;
        BreakIterator it = BreakIterator.getCharacterInstance(Locale.ROOT); it.setText(text);
        for (int s = it.first(), e = it.next(); e != BreakIterator.DONE; s = e, e = it.next()) clusters.add(text.substring(s, e));
        return clusters;
    }

    private static String joinClusters(List<String> c, int n) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < n && i < c.size(); i++) out.append(c.get(i));
        return out.toString();
    }

    private static boolean isWhitespaceCluster(String c) {
        if (c == null || c.isEmpty()) return true;
        for (int i = 0, cp; i < c.length(); i += Character.charCount(cp)) if (!Character.isWhitespace(cp = c.codePointAt(i))) return false;
        return true;
    }

    private static boolean isReadableTokenCluster(String c) {
        if (c == null || c.isEmpty() || isEmojiOrPictographCluster(c)) return false;
        for (int i = 0, cp; i < c.length(); i += Character.charCount(cp)) if (Character.isLetterOrDigit(cp = c.codePointAt(i))) return true;
        return false;
    }

    private static boolean endsWithLetterOrMark(CharSequence text) {
        if (text == null || text.length() == 0) return false;
        int cp = Character.codePointBefore(text, text.length()), type = Character.getType(cp);
        return Character.isLetter(cp) || type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK;
    }

    private static boolean isEmojiOrPictographCluster(String c) {
        if (c == null || c.isEmpty()) return false;
        for (int i = 0, cp; i < c.length(); i += Character.charCount(cp)) {
            cp = c.codePointAt(i);
            if (cp == 0xFE0F || cp == 0x20E3 || (cp >= 0x1F000 && cp <= 0x1FAFF) || (cp >= 0x2600 && cp <= 0x27BF)
                    || (Character.getType(cp) == Character.OTHER_SYMBOL && cp >= 0x2000)) return true;
        }
        return false;
    }

    private static boolean isCjkOrHangulCluster(String cluster) {
        int cp = firstBaseCodePoint(cluster);
        if (cp < 0) return false;
        Character.UnicodeScript s = Character.UnicodeScript.of(cp);
        return s == Character.UnicodeScript.HAN || s == Character.UnicodeScript.HIRAGANA
                || s == Character.UnicodeScript.KATAKANA || s == Character.UnicodeScript.HANGUL || s == Character.UnicodeScript.BOPOMOFO;
    }

    private static boolean isComplexNonLatinCluster(String cluster) {
        int cp = firstBaseCodePoint(cluster);
        if (cp < 0) return false;
        Character.UnicodeScript s = Character.UnicodeScript.of(cp);
        return s != Character.UnicodeScript.LATIN && s != Character.UnicodeScript.CYRILLIC
                && s != Character.UnicodeScript.GREEK && s != Character.UnicodeScript.COMMON && !isCjkOrHangulCluster(cluster);
    }

    private static int firstBaseCodePoint(String c) {
        if (c == null || c.isEmpty()) return -1;
        for (int i = 0, cp; i < c.length(); i += Character.charCount(cp)) if (Character.isLetterOrDigit(cp = c.codePointAt(i))) return cp;
        return c.codePointAt(0);
    }
}
