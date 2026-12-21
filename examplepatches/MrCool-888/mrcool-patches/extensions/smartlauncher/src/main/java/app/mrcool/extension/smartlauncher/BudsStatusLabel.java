package app.mrcool.extension.smartlauncher;

import android.appwidget.AppWidgetHostView;
import android.appwidget.AppWidgetProviderInfo;
import android.text.Layout;
import android.text.TextPaint;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.WeakHashMap;

public final class BudsStatusLabel {
    // RemoteViews may replace the entire subtree asynchronously, or reuse a TextView
    // for a different status. Keep only the original scales of views we changed.
    private static final WeakHashMap<TextView, Adjustment> adjustments = new WeakHashMap<>();
    private static final View.OnLayoutChangeListener onLayout =
            (view, l, t, r, b, oldL, oldT, oldR, oldB) -> fit(view, r - l != oldR - oldL);

    private static final class Adjustment {
        final float originalScale;
        final int maxWidth;

        Adjustment(TextView label) {
            originalScale = label.getTextScaleX();
            maxWidth = label.getMaxWidth();
        }
    }

    public static void watch(AppWidgetHostView host) {
        AppWidgetProviderInfo info = host.getAppWidgetInfo();
        if (info == null || info.provider == null
                || !WidgetConfiguration.BUDS_PACKAGE.equals(info.provider.getPackageName())) return;
        host.addOnLayoutChangeListener(onLayout);
        host.post(() -> fit(host, false));
    }

    static void fit(View view, boolean resized) {
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) fit(group.getChildAt(i), resized);
            return;
        }
        if (!(view instanceof TextView)) return;
        TextView label = (TextView) view;
        Adjustment previous = adjustments.get(label);
        // Let wrap_content measure at the original scale again when the available space changes.
        if (!"Disconnected".contentEquals(label.getText())
                || (previous != null && (resized || previous.maxWidth != label.getMaxWidth()))) {
            if (previous != null) {
                adjustments.remove(label);
                label.setTextScaleX(previous.originalScale);
            }
            return;
        }
        int width = label.getWidth() - label.getCompoundPaddingLeft() - label.getCompoundPaddingRight();
        Layout layout = label.getLayout();
        if (width <= 1 || layout == null) return;
        // A wrap_content label can shrink after fitting. Don't keep tightening it on every layout.
        boolean fits = layout.getLineCount() == 1 && layout.getEllipsisCount(0) == 0;
        if (fits && previous == null) return;
        float normal = previous == null ? label.getTextScaleX() : previous.originalScale;
        TextPaint paint = new TextPaint(label.getPaint());
        paint.setTextScaleX(normal);
        float scale = normal;
        if (Layout.getDesiredWidth(label.getText(), paint) > width) {
            if (fits) return;
            // Android rounds individual glyph advances. Measure the scaled text instead
            // of assuming the rendered width is proportional to the scale.
            float low = normal * 0.8f;
            float high = normal;
            paint.setTextScaleX(low);
            if (Layout.getDesiredWidth(label.getText(), paint) <= width) {
                for (int i = 0; i < 7; i++) {
                    float mid = (low + high) / 2;
                    paint.setTextScaleX(mid);
                    if (Layout.getDesiredWidth(label.getText(), paint) <= width) low = mid;
                    else high = mid;
                }
                scale = low;
            }
        }
        if (scale == normal) adjustments.remove(label);
        else if (previous == null) adjustments.put(label, new Adjustment(label));
        if (scale != label.getTextScaleX()) label.setTextScaleX(scale);
    }
}
