package app.morphe.extension.swiftkey.mods.layout;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextPaint;

import java.util.List;

/** Draws a miniature keyboard bitmap from a parsed SwiftKey layout. */
public final class LayoutPreviewRenderer {
    private LayoutPreviewRenderer() {}

    public static Bitmap render(SwiftKeyLayoutCodec.Layout layout, int w, int h) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        c.drawColor(0xFF17191F);
        if (layout == null) return bmp;

        // Keep only visible rows and cap the preview at five rows.
        java.util.ArrayList<SwiftKeyLayoutCodec.Row> rows = new java.util.ArrayList<>();
        double totalHeight = 0;
        for (SwiftKeyLayoutCodec.Row row : layout.rows) {
            if (row == null || row.keys == null || row.keys.isEmpty()) continue;
            rows.add(row);
            totalHeight += Math.max(0.1, row.height);
            if (rows.size() >= 5) break;
        }
        if (rows.isEmpty() || totalHeight <= 0) return bmp;

        float pad = w * 0.014f;
        float gap = Math.max(1f, w * 0.008f);
        float availH = h - pad * 2f - gap * (rows.size() - 1);
        float y = pad;
        for (SwiftKeyLayoutCodec.Row row : rows) {
            float rowH = (float) (availH * (Math.max(0.1, row.height) / totalHeight));
            float totalWidth = 0;
            for (SwiftKeyLayoutCodec.Key key : row.keys) totalWidth += Math.max(0.01, key.width);
            float availW = w - pad * 2f - gap * (row.keys.size() - 1);
            float x = pad;
            for (SwiftKeyLayoutCodec.Key key : row.keys) {
                float kw = availW * (float) (Math.max(0.01, key.width) / totalWidth);
                RectF rect = new RectF(x, y, x + kw, y + rowH);
                boolean func = key.isSpacebar() || key.isIconKey() || !isLetterLike(key);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(key.isSpacebar() ? 0xFF232732 : func ? 0xFF3A4050 : 0xFF2C303B);
                bg.setCornerRadius(rowH * 0.18f);
                bg.setBounds(Math.round(rect.left), Math.round(rect.top), Math.round(rect.right), Math.round(rect.bottom));
                bg.draw(c);

                String text = SwiftKeyLayoutCodec.keyDisplayText(key);
                if (key.isSpacebar()) text = "SwiftKey";
                if (text == null) text = "";
                text = text.trim();
                if (text.isEmpty()) {
                    String alt = key.altLabel == null ? "" : key.altLabel.trim();
                    text = alt;
                }
                if (text.length() > 6) text = text.substring(0, 6);
                if (!text.isEmpty()) {
                    float textSize = Math.min(rowH * 0.46f, (kw * 0.82f) / Math.max(1, text.length()) * 1.55f);
                    TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
                    tp.setColor(0xFFF2F4F8);
                    tp.setTextSize(Math.max(5f, textSize));
                    tp.setTypeface(Typeface.create("sans-serif", key.isSpacebar() ? Typeface.BOLD : Typeface.NORMAL));
                    c.drawText(text, rect.centerX() - tp.measureText(text) / 2f, rect.centerY() + tp.getTextSize() * 0.36f, tp);
                }
                String hint = SwiftKeyLayoutCodec.hintPreviewText(key);
                if (hint != null && !hint.isEmpty() && !hint.equals(text) && hint.length() <= 4 && kw > rowH * 0.65f) {
                    TextPaint hp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
                    hp.setColor(0xFF9DA5B4);
                    hp.setTextSize(Math.max(4f, rowH * 0.24f));
                    c.drawText(hint, rect.right - hp.measureText(hint) - rowH * 0.12f,
                            rect.top + hp.getTextSize() + rowH * 0.08f, hp);
                }
                x += kw + gap;
            }
            y += rowH + gap;
        }
        return bmp;
    }

    private static boolean isLetterLike(SwiftKeyLayoutCodec.Key key) {
        String label = SwiftKeyLayoutCodec.keyDisplayText(key);
        if (label == null) return false;
        label = label.trim();
        if (label.isEmpty() || label.length() > 3) return false;
        for (int i = 0; i < label.length(); i++) {
            if (!Character.isLetterOrDigit(label.charAt(i))) return false;
        }
        return true;
    }
}
