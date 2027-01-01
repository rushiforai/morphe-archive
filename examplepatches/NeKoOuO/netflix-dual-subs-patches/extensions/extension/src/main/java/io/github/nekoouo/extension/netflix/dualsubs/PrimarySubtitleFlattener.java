/*
 * [INPUT]: Canvas 輸出、DualSubsConfig 與 SubtitleLine
 * [OUTPUT]: 合併水平 Cue，套用可還原字型並回報畫筆與區間
 * [POS]: DualSubsRuntime 與播放控制器共用的主字幕狀態
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.TextPaint;
import android.view.View;
import android.view.ViewParent;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

final class PrimarySubtitleFlattener {
    private static final Map<View, OrigState> STATES = new WeakHashMap<>();

    private PrimarySubtitleFlattener() {}

    private static final class OrigState {
        final Field cues;
        final Field size;
        final Field captionStyle;
        List<?> original;
        List<?> generated;
        float fraction;
        int width;
        int height;
        Object style;
        Object originalStyle;
        Object overrideStyle;
        DualSubsPrefs.Font appliedFont;
        int horizontalIndex;
        float origBasePx;
        float fittedFraction;
        int baseWidth;

        OrigState(View view) {
            cues = ReflectionHelper.findField(view.getClass(), DualSubsConfig.primaryCues());
            size = ReflectionHelper.findField(view.getClass(), DualSubsConfig.primarySize());
            captionStyle = ReflectionHelper.findField(view.getClass(), DualSubsConfig.primaryStyle());
        }

        void restore(View view) throws IllegalAccessException {
            restoreStyle(view);
            if (generated != null && cues.get(view) == generated) {
                cues.set(view, original);
                size.setFloat(view, fraction);
            }
            generated = null;
            original = null;
        }

        void restoreStyle(View view) throws IllegalAccessException {
            if (overrideStyle != null && captionStyle.get(view) == overrideStyle) {
                captionStyle.set(view, originalStyle);
            }
            overrideStyle = null;
            originalStyle = null;
            appliedFont = null;
        }

        Object applyFont(View view, DualSubsPrefs.Font font) throws ReflectiveOperationException {
            Object current = captionStyle.get(view);
            if (current == overrideStyle && font == appliedFont) return current;
            restoreStyle(view);
            current = captionStyle.get(view);
            if (current == null || font == DualSubsPrefs.Font.PRIMARY) return current;
            Class<?> type = current.getClass();
            Typeface face = SubtitleTextView.typeface(font, null);
            Field color = ReflectionHelper.findField(type, DualSubsConfig.foregroundColor());
            int foreground = color.getInt(current);
            Object copy = type.getConstructor(int.class, int.class, int.class, int.class, int.class, Typeface.class)
                    .newInstance(foreground,
                            type.getField(DualSubsConfig.captionBackground()).getInt(current),
                            type.getField(DualSubsConfig.captionWindow()).getInt(current),
                            type.getField(DualSubsConfig.edgeType()).getInt(current),
                            type.getField(DualSubsConfig.edgeColor()).getInt(current), face);
            // A constructor hook can substitute the face. Only correct our unpublished copy.
            Field field = ReflectionHelper.findField(type, DualSubsConfig.styleTypeface());
            if (field.get(copy) != face) field.set(copy, face);
            if (color.getInt(copy) != foreground) color.setInt(copy, foreground);
            originalStyle = current;
            overrideStyle = copy;
            appliedFont = font;
            captionStyle.set(view, copy);
            return copy;
        }

        void update(View view, DualSubsPrefs.Font font) throws ReflectiveOperationException {
            List<?> current = (List<?>) cues.get(view);
            int w = view.getWidth() - view.getPaddingLeft() - view.getPaddingRight();
            int h = view.getHeight() - view.getPaddingTop() - view.getPaddingBottom();
            // kGf uses right + paddingRight for its font basis, but subtracts it for layout.
            int fontWidth = w + 2 * view.getPaddingRight();
            Object currentStyle = applyFont(view, font);
            if (generated == null || current != generated) {
                original = current;
                fraction = size.getFloat(view);
                generated = null;
            } else if (size.getFloat(view) != fittedFraction) {
                fraction = size.getFloat(view);
            } else if (w == width && h == height && fontWidth == baseWidth && currentStyle == style) {
                return;
            }
            if (original == null || original.isEmpty() || w <= 0 || h <= 0 || fraction <= 0) return;
            baseWidth = fontWidth;
            width = w;
            height = h;
            style = currentStyle;
            List<Object> merged = new ArrayList<>(original.size());
            StringBuilder text = new StringBuilder();
            int index = -1;
            for (Object cue : original) {
                if (ReflectionHelper.readObjectField(cue, DualSubsConfig.cueBitmap()) != null ||
                        !Integer.valueOf(Integer.MIN_VALUE).equals(ReflectionHelper.readObjectField(cue, DualSubsConfig.cueVertical()))) {
                    merged.add(cue);
                    continue;
                }
                Object value = ReflectionHelper.readObjectField(cue, DualSubsConfig.cueText());
                if (!(value instanceof CharSequence)) {
                    merged.add(cue);
                    continue;
                }
                if (index < 0) {
                    index = merged.size();
                    merged.add(cue);
                }
                text.append(value).append(' ');
            }
            if (index < 0) return;
            String line = SubtitleLine.flatten(text);
            if (line.isEmpty()) return;
            merged.set(index, copyWithText(merged.get(index), line));
            horizontalIndex = index;
            origBasePx = fraction * Math.min(fontWidth, h);
            TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
            paint.setTypeface((Typeface) ReflectionHelper.readObjectField(style, DualSubsConfig.styleTypeface()));
            paint.setTextSize(origBasePx);
            int available = w - 2 * Math.round(origBasePx * 0.125f);
            fittedFraction = fraction * SubtitleLine.scale(paint, line, available);
            generated = merged;
            cues.set(view, merged);
            size.setFloat(view, fittedFraction);
        }

        // dispatchDraw updates painter.i and K after our entry hook. Read the finished
        // layout, including explicit cue positions and the effective bottom padding.
        void capture(View view, View host, DualSubsOverlayViews overlay) {
            if (generated == null || ReflectionHelper.readObjectField(view, DualSubsConfig.primaryCues()) != generated) return;
            Object painters = ReflectionHelper.readObjectField(view, DualSubsConfig.primaryPainters());
            if (!(painters instanceof List) || horizontalIndex >= ((List<?>) painters).size()) return;
            Object painter = ((List<?>) painters).get(horizontalIndex);
            Object layout = ReflectionHelper.readObjectField(painter, DualSubsConfig.painterLayout());
            Object top = ReflectionHelper.readObjectField(painter, DualSubsConfig.painterTop());
            Object inset = ReflectionHelper.readObjectField(painter, DualSubsConfig.painterInset());
            if (!(layout instanceof Layout) || !(top instanceof Integer) || !(inset instanceof Float)) return;
            Layout line = (Layout) layout;
            if (line.getHeight() <= 0 || line.getText().length() == 0) return;
            int y = (int) top + Math.round((float) inset);
            for (View child = view; child != host; ) {
                if (!(child.getParent() instanceof View)) return;
                View parent = (View) child.getParent();
                y += Math.round(child.getY()) - parent.getScrollY();
                child = parent;
            }
            if (style != ReflectionHelper.readObjectField(view, DualSubsConfig.primaryStyle())) return;
            Typeface nativeFace = originalStyle == null ? line.getPaint().getTypeface()
                    : (Typeface) ReflectionHelper.readObjectField(originalStyle, DualSubsConfig.styleTypeface());
            overlay.setPrimary(host, y, y + line.getHeight(), origBasePx, style, line.getPaint(), nativeFace);
        }
    }

    private static Object copyWithText(Object cue, String line) throws ReflectiveOperationException {
        Object builder = cue.getClass().getMethod(DualSubsConfig.cueBuilder()).invoke(cue);
        Class<?> type = builder.getClass();
        type.getField(DualSubsConfig.builderText()).set(builder, line);
        type.getField(DualSubsConfig.builderWidth()).setFloat(builder, -Float.MAX_VALUE);
        return type.getMethod(DualSubsConfig.builderBuild()).invoke(builder);
    }

    static void prepare(View view, View host, boolean enabled, DualSubsOverlayViews overlay) {
        ViewParent parent = view.getParent();
        while (parent != null && parent != host) {
            if (parent.getClass().getName().equals(DualSubsConfig.previewClass())) break;
            parent = parent.getParent();
        }
        try {
            OrigState state = STATES.get(view);
            if (host == null || parent != host) {
                if (state != null) STATES.remove(view).restore(view);
                return;
            }
            if (state == null) {
                state = new OrigState(view);
                STATES.put(view, state);
            }
            if (!enabled) {
                state.restore(view);
                return;
            }
            state.update(view, overlay.font());
            if (state.generated != null) {
                OrigState frame = state;
                view.post(() -> frame.capture(view, host, overlay));
            }
        } catch (ReflectiveOperationException | RuntimeException ex) {
            DualSubsLog.w("Cannot prepare primary subtitles", ex);
        }
    }

    static void refresh(boolean active) {
        for (Map.Entry<View, OrigState> entry : STATES.entrySet()) {
            View view = entry.getKey();
            try {
                if (!active) entry.getValue().restore(view);
                else entry.getValue().restoreStyle(view);
                view.invalidate();
            } catch (IllegalAccessException ex) {
                DualSubsLog.w("Cannot restore primary subtitles", ex);
            }
        }
    }
}
