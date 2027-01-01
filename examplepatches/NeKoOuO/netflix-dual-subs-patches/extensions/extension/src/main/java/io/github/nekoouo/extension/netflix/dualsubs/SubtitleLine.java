/*
 * [INPUT]: 字幕文字、TextPaint 與可用寬度
 * [OUTPUT]: 單行文字與縮放比例
 * [POS]: 主副字幕共用的斷行與量測規則
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import android.text.TextPaint;

final class SubtitleLine {
    private static final float MIN_SCALE = 0.62f;
    private static final float FIT_MARGIN = 0.96f;

    private SubtitleLine() {}

    static String flatten(CharSequence text) {
        StringBuilder result = new StringBuilder(text.length());
        int previous = -1;
        boolean space = false;
        for (int i = 0; i < text.length();) {
            int point = Character.codePointAt(text, i);
            i += Character.charCount(point);
            if (Character.isWhitespace(point) || Character.isSpaceChar(point)) {
                space = previous >= 0;
                continue;
            }
            if (space && !(isCjk(previous) && isCjk(point))) result.append(' ');
            result.appendCodePoint(point);
            previous = point;
            space = false;
        }
        return result.toString();
    }

    private static boolean isCjk(int point) {
        return Character.isIdeographic(point) || (point >= 0x3000 && point <= 0x31ff)
                || (point >= 0xac00 && point <= 0xd7af) || (point >= 0xff01 && point <= 0xff9f);
    }

    static float scale(TextPaint paint, String line, int available) {
        float measured = paint.measureText(line);
        return measured <= available || measured == 0 ? 1f : Math.max(MIN_SCALE, FIT_MARGIN * available / measured);
    }
}
