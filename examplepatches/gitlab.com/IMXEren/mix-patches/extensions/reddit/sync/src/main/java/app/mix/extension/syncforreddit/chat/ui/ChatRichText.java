/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.chat.ui;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.LineBackgroundSpan;
import android.text.style.QuoteSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.ReplacementSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.text.style.SubscriptSpan;
import android.text.style.SuperscriptSpan;
import android.text.style.TypefaceSpan;
import android.text.style.URLSpan;
import android.text.style.UnderlineSpan;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.mix.extension.reddit.Diagnostics;
import app.mix.extension.syncforreddit.settings.SettingsUiBridge;

/** Renders the text elements of Reddit's RTJSON document in a chat bubble. */
final class ChatRichText {
    private static final String LOG_TAG = "MixChatFormat";
    private static final int BOLD = 1;
    private static final int ITALIC = 2;
    private static final int UNDERLINE = 4;
    private static final int STRIKE = 8;
    private static final int SUBSCRIPT = 16;
    private static final int SUPERSCRIPT = 32;
    private static final int CODE = 64;
    private static final int SPOILER = 128;
    private static final int MAX_DEPTH = 24;
    private static final float SCRIPT_SCALE = 0.8f;

    private ChatRichText() {}

    static SpannableStringBuilder render(String json) {
        try {
            SpannableStringBuilder result = new SpannableStringBuilder();
            return children(result, new JSONObject(json).getJSONArray("document"), "\n\n", 0)
                    && result.length() != 0 ? result : null;
        } catch (JSONException | StackOverflowError invalidDocument) {
            reject("invalid-document");
            return null;
        }
    }

    private static boolean children(SpannableStringBuilder out, JSONArray nodes, String separator, int depth) {
        if (nodes == null || depth >= MAX_DEPTH) return reject("missing-children-or-depth");
        for (int i = 0; i < nodes.length(); i++) {
            if (i != 0) out.append(separator);
            JSONObject node = nodes.optJSONObject(i);
            if (node == null || !append(out, node, depth + 1)) return false;
        }
        return true;
    }

    private static boolean append(SpannableStringBuilder out, JSONObject node, int depth) {
        int start = out.length();
        JSONArray content = node.optJSONArray("c");
        String kind = node.optString("e");
        switch (kind) {
            case "par": return children(out, content, "", depth);
            case "li": return children(out, content, "\n", depth);
            case "list":
                if (content == null || depth >= MAX_DEPTH) return false;
                for (int i = 0; i < content.length(); i++) {
                    if (i != 0) out.append('\n');
                    if (node.optBoolean("o")) out.append(Integer.toString(i + 1)).append(". ");
                    else out.append("• ");
                    JSONObject item = content.optJSONObject(i);
                    if (item == null || !append(out, item, depth + 1)) return false;
                }
                return true;
            case "blockquote":
                if (!children(out, content, "\n\n", depth)) return false;
                span(out, new QuoteSpan(), start, out.length());
                return true;
            case "h":
            case "code":
                boolean code = "code".equals(node.optString("e"));
                if (!children(out, content, code ? "\n" : "", depth)) return false;
                span(out, code ? new TypefaceSpan("monospace") : new StyleSpan(Typeface.BOLD), start, out.length());
                return true;
            case "table": return table(out, node, depth);
            case "br": out.append('\n'); return true;
            case "hr":
                out.append('\uFFFC');
                span(out, new Divider(), start, out.length());
                return true;
            case "text":
            case "raw":
                return text(out, node, start);
            case "link":
                String url = node.optString("u");
                if (!text(out, node, start)) return false;
                String scheme = Uri.parse(url).getScheme();
                if ("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme)) {
                    span(out, new URLSpan(url), start, out.length());
                } else {
                    URLSpan shortcut = SettingsUiBridge.shortcutSpan(url);
                    if (shortcut != null) span(out, shortcut, start, out.length());
                }
                return true;
            case "spoilertext": case "u/": case "r/": case "c/": case "p/":
            case "img": case "gif": case "video":
                return reject(kind);
            default: return reject("unknown-element");
        }
    }

    private static boolean table(SpannableStringBuilder out, JSONObject node, int depth) {
        JSONArray header = node.optJSONArray("h");
        JSONArray rows = node.optJSONArray("c");
        int start = out.length();
        if (header != null && header.length() != 0) {
            if (!tableRow(out, header, depth)) return false;
            span(out, new StyleSpan(Typeface.BOLD), start, out.length());
        }
        if (rows != null) for (int i = 0; i < rows.length(); i++) {
            if (out.length() > start) out.append('\n');
            if (!tableRow(out, rows.optJSONArray(i), depth)) return false;
        }
        return out.length() > start || reject("empty-table");
    }

    private static boolean tableRow(SpannableStringBuilder out, JSONArray cells, int depth) {
        if (cells == null) return reject("invalid-table-row");
        for (int i = 0; i < cells.length(); i++) {
            if (i != 0) out.append("  |  ");
            JSONObject cell = cells.optJSONObject(i);
            if (cell == null || !children(out, cell.optJSONArray("c"), "", depth)) return reject("invalid-table-cell");
        }
        return true;
    }

    private static boolean reject(String reason) {
        if (Diagnostics.tracing()) Diagnostics.trace(LOG_TAG, "reddit-rich-text fallback=" + reason);
        return false;
    }

    private static boolean text(SpannableStringBuilder out, JSONObject node, int start) {
        String value = node.optString("t", "");
        out.append(value);
        JSONArray runs = node.optJSONArray("f");
        if (runs == null) return true;
        for (int i = 0; i < runs.length(); i++) {
            JSONArray run = runs.optJSONArray(i);
            if (run == null || run.length() != 3) continue;
            int flags = run.optInt(0);
            if ((flags & SPOILER) != 0) return reject("spoiler-span");
            int offset = run.optInt(1, -1);
            int length = run.optInt(2, -1);
            if (offset < 0 || length <= 0 || offset > value.length() || length > value.length() - offset) continue;
            int from = start + offset;
            int to = from + length;
            if ((flags & BOLD) != 0) span(out, new StyleSpan(Typeface.BOLD), from, to);
            if ((flags & ITALIC) != 0) span(out, new StyleSpan(Typeface.ITALIC), from, to);
            if ((flags & UNDERLINE) != 0) span(out, new UnderlineSpan(), from, to);
            if ((flags & STRIKE) != 0) span(out, new StrikethroughSpan(), from, to);
            if ((flags & SUBSCRIPT) != 0) span(out, new SubscriptSpan(), from, to);
            if ((flags & SUPERSCRIPT) != 0) span(out, new SuperscriptSpan(), from, to);
            if ((flags & (SUBSCRIPT | SUPERSCRIPT)) != 0) span(out, new RelativeSizeSpan(SCRIPT_SCALE), from, to);
            if ((flags & CODE) != 0) span(out, new TypefaceSpan("monospace"), from, to);
        }
        return true;
    }

    static final class Divider extends ReplacementSpan implements LineBackgroundSpan {
        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt metrics) {
            return 1;
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end, float x,
                         int top, int baseline, int bottom, Paint paint) {}

        @Override
        public void drawBackground(Canvas canvas, Paint paint, int left, int right, int top, int baseline,
                                   int bottom, CharSequence text, int start, int end, int lineNumber) {
            float center = (top + bottom) / 2f;
            float halfThickness = Math.max(1f, paint.getTextSize() / 16f) / 2f;
            int alpha = paint.getAlpha();
            paint.setAlpha(alpha / 3);
            canvas.drawRect(left, center - halfThickness, right, center + halfThickness, paint);
            paint.setAlpha(alpha);
        }
    }

    private static void span(SpannableStringBuilder out, Object span, int start, int end) {
        if (start < end) out.setSpan(span, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }
}
