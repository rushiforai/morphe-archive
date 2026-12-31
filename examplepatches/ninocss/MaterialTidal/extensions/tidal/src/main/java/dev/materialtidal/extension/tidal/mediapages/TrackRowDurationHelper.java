package dev.materialtidal.extension.tidal.mediapages;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dev.materialtidal.extension.tidal.playlist.ExpressiveMediaStyleKit;

/**
 * Draws a subtle theme-tinted track duration label next to a row's options button on phone media
 * pages by reading {@code duration=...} from the adapter's {@code ViewState} model.
 * Ported and adapted from memehammad/CiderTidal (GPL-3.0) with field caching and Light/Dark tinting.
 */
final class TrackRowDurationHelper {

    private static final Pattern DURATION_PATTERN = Pattern.compile("[(\\s]duration=([0-9]+(?::[0-9]{2})*)[,)]");
    private static final WeakHashMap<View, DurationLabel> LABELS = new WeakHashMap<>();
    private static final WeakHashMap<View, Integer> BASE_PADDING = new WeakHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Field[]> CLASS_FIELDS = new ConcurrentHashMap<>();
    private static final float ROOM_DP = 44f;
    private static final float GAP_DP = 6f;

    private TrackRowDurationHelper() {
    }

    static void apply(RecyclerView rv, View row, int idOptions, int textColor, float density) {
        if (rv == null || row == null) {
            return;
        }
        int pos = rv.getChildAdapterPosition(row);
        String text = read(rv, pos);
        applyText(row, idOptions, text, textColor, density);
    }

    static void updateColor(View row, int idOptions, int textColor) {
        if (row == null) {
            return;
        }
        View options = ExpressiveMediaStyleKit.findView(row, idOptions);
        if (options == null) {
            return;
        }
        DurationLabel label = LABELS.get(options);
        if (label != null && label.paint.getColor() != textColor) {
            label.paint.setColor(textColor);
            options.invalidate();
        }
    }

    private static String read(RecyclerView rv, int pos) {
        RecyclerView.Adapter<?> adapter = rv != null ? rv.getAdapter() : null;
        if (adapter == null || pos < 0) {
            return "";
        }
        int count = adapter.getItemCount();
        if (pos >= count) {
            return "";
        }
        try {
            List<?> items = findItems(adapter, count, 0);
            if (items == null || pos >= items.size()) {
                return "";
            }
            Object item = items.get(pos);
            if (item == null) {
                return "";
            }
            for (Field f : getCachedFields(item.getClass())) {
                if (f.getType().isPrimitive()) {
                    continue;
                }
                Object v = f.get(item);
                if (v == null) {
                    continue;
                }
                String s = v.toString();
                if (!s.startsWith("ViewState(")) {
                    continue;
                }
                Matcher m = DURATION_PATTERN.matcher(s);
                if (m.find()) {
                    return format(m.group(1));
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static Field[] getCachedFields(Class<?> cls) {
        Field[] cached = CLASS_FIELDS.get(cls);
        if (cached != null) {
            return cached;
        }
        java.util.ArrayList<Field> list = new java.util.ArrayList<>();
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                try {
                    f.setAccessible(true);
                    list.add(f);
                } catch (Throwable ignored) {
                }
            }
        }
        Field[] result = list.toArray(new Field[0]);
        CLASS_FIELDS.put(cls, result);
        return result;
    }

    private static String format(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        if (raw.indexOf(':') >= 0) {
            return raw.length() == 5 && raw.charAt(0) == '0' ? raw.substring(1) : raw;
        }
        int sec = Integer.parseInt(raw);
        if (sec <= 0) {
            return "";
        }
        return sec >= 3600
                ? String.format(Locale.US, "%d:%02d:%02d", sec / 3600, (sec / 60) % 60, sec % 60)
                : String.format(Locale.US, "%d:%02d", sec / 60, sec % 60);
    }

    private static List<?> findItems(Object holder, int count, int depth) throws IllegalAccessException {
        for (Field f : getCachedFields(holder.getClass())) {
            if (f.getType().isPrimitive()) {
                continue;
            }
            Object v = f.get(holder);
            if (v instanceof List && ((List<?>) v).size() == count) {
                return (List<?>) v;
            }
            if (v != null && depth == 0 && v.getClass().getName().contains("Differ")) {
                List<?> inner = findItems(v, count, 1);
                if (inner != null) {
                    return inner;
                }
            }
        }
        return null;
    }

    private static void applyText(View row, int idOptions, String text, int textColor, float density) {
        View options = ExpressiveMediaStyleKit.findView(row, idOptions);
        if (options == null) {
            return;
        }
        Integer base = BASE_PADDING.get(options);
        if (base == null) {
            base = options.getPaddingStart();
            BASE_PADDING.put(options, base);
        }
        boolean show = text != null && !text.isEmpty();
        int targetStart = base + (show ? Math.round(ROOM_DP * density) : 0);
        if (options.getPaddingStart() != targetStart) {
            options.setPaddingRelative(
                    targetStart,
                    options.getPaddingTop(),
                    options.getPaddingEnd(),
                    options.getPaddingBottom()
            );
        }
        DurationLabel label = LABELS.get(options);
        if (label == null) {
            if (!show) {
                return;
            }
            label = new DurationLabel(density, textColor);
            LABELS.put(options, label);
            options.getOverlay().add(label);
            final DurationLabel l = label;
            options.addOnLayoutChangeListener((v, a, b, c, d, e, f, g, h) ->
                    l.setBounds(0, 0, v.getWidth(), v.getHeight()));
        }
        label.paint.setColor(textColor);
        label.text = show ? text : "";
        label.rtl = options.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        label.setBounds(0, 0, options.getWidth(), options.getHeight());
        label.anchor = (ROOM_DP - GAP_DP) * density;
        options.invalidate();
    }

    private static final class DurationLabel extends Drawable {
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        String text = "";
        float anchor;
        boolean rtl;

        DurationLabel(float density, int textColor) {
            paint.setTextSize(12.5f * density);
            paint.setColor(textColor);
        }

        @Override
        public void draw(Canvas canvas) {
            if (text.isEmpty()) {
                return;
            }
            Paint.FontMetrics fm = paint.getFontMetrics();
            float baseline = getBounds().exactCenterY() - (fm.ascent + fm.descent) * 0.5f;
            paint.setTextAlign(rtl ? Paint.Align.LEFT : Paint.Align.RIGHT);
            float x = rtl ? getBounds().right - anchor : anchor;
            canvas.drawText(text, x, baseline, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter cf) {
            paint.setColorFilter(cf);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
