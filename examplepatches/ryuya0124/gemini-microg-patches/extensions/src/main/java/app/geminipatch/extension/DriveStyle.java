package app.geminipatch.extension;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.*;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;

/** Resource-independent Material 3 shapes and type for the embedded picker. */
final class DriveStyle {
    final Context context;
    final int background, surface, surfaceHigh, ink, secondary, accent, onAccent, selected, outline, tint;
    final boolean dark;

    DriveStyle(Context c) {
        context = c;
        dark = (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        background = dark ? 0xff131314 : 0xfff8fafd;
        surface = dark ? 0xff1e1f20 : Color.WHITE;
        surfaceHigh = dark ? 0xff282a2c : 0xffe9eef6;
        ink = dark ? 0xffe3e3e3 : 0xff1f1f1f;
        secondary = dark ? 0xffc4c7c5 : 0xff444746;
        accent = dark ? 0xffa8c7fa : 0xff0b57d0;
        onAccent = dark ? 0xff062e6f : Color.WHITE;
        selected = dark ? 0xff004a77 : 0xffd3e3fd;
        outline = dark ? 0xff494b4e : 0xffc4c7c5;
        tint = dark ? 0xffc2e7ff : 0xff041e49;
    }

    int dp(int value) { return Math.round(value * context.getResources().getDisplayMetrics().density); }

    Drawable shape(int color, int radius, boolean border) {
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(radius));
        g.setColor(color);
        if (border) g.setStroke(dp(1), outline);
        return g;
    }

    Drawable touch(int color, int radius, boolean border) {
        return new RippleDrawable(ColorStateList.valueOf(dark ? 0x30ffffff : 0x1a174ea6),
                shape(color, radius, border), shape(Color.WHITE, radius, false));
    }

    LinearLayout row() {
        LinearLayout v = new LinearLayout(context);
        v.setGravity(Gravity.CENTER_VERTICAL);
        return v;
    }

    LinearLayout column() {
        LinearLayout v = new LinearLayout(context);
        v.setOrientation(LinearLayout.VERTICAL);
        return v;
    }

    TextView text(String value, int size, int color, boolean medium) {
        TextView v = new TextView(context);
        v.setText(value);
        v.setTextColor(color);
        v.setTextSize(size);
        v.setTypeface(Typeface.create(medium ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        v.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        v.setLineSpacing(0, 1.12f);
        return v;
    }

    void button(TextView view, int bg, int fg, int radius, boolean border) {
        view.setTextColor(fg);
        view.setBackground(touch(bg, radius, border));
        view.setPadding(dp(16), dp(7), dp(16), dp(7));
        view.setGravity(Gravity.CENTER);
    }

    ImageView icon(String kind, int color, int padding) {
        ImageView v = new ImageView(context);
        v.setImageDrawable(new Glyph(kind, color));
        int pad = dp(padding);
        v.setPadding(pad, pad, pad, pad);
        return v;
    }

    static final class Glyph extends Drawable {
        final String kind;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Glyph(String type, int color) {
            kind = type;
            paint.setColor(color);
            paint.setStrokeWidth(1.8f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }
        private void line(Canvas canvas, float... xy) {
            Path path = new Path();
            path.moveTo(xy[0], xy[1]);
            for (int i = 2; i < xy.length; i += 2) path.lineTo(xy[i], xy[i+1]);
            canvas.drawPath(path, paint);
        }
        @Override public void draw(Canvas c) {
            Rect b = getBounds();
            c.save();
            c.translate(b.left, b.top);
            c.scale(b.width() / 24f, b.height() / 24f);
            paint.setStyle(Paint.Style.STROKE);
            switch (kind) {
                case "close": line(c, 6,6,18,18); line(c, 18,6,6,18); break;
                case "search": c.drawCircle(10,10,6.5f,paint); line(c, 15,15,21,21); break;
                case "back": line(c, 11,5,4,12,11,19); line(c,4,12,20,12); break;
                case "forward": line(c,13,5,20,12,13,19); line(c,20,12,4,12); break;
                case "check": line(c, 5,12,10,17,19,7); break;
                case "folder":
                    paint.setStyle(Paint.Style.FILL);
                    c.drawRoundRect(2,6,22,20,2,2,paint);
                    line(c, 2,9,2,5,3,4,10,4,14,8); break;
                case "cloud":
                    Path cloud = new Path();
                    cloud.moveTo(7,19);
                    cloud.cubicTo(0,19,0,9,6,9);
                    cloud.cubicTo(8,1,19,4,18,11);
                    cloud.cubicTo(24,11,23,19,18,19);
                    cloud.close();
                    c.drawPath(cloud,paint); line(c,9,13,11,15,15,11); break;
                case "image":
                    c.drawRoundRect(3,3,21,21,3,3,paint);
                    c.drawCircle(8,8,1,paint);
                    line(c,4,18,10,12,13,15,17,10,21,15); break;
                case "link": line(c,5,19,19,5); line(c,9,5,19,5,19,15); break;
                default:
                    line(c,5,3,14,3,19,8,19,21,5,21,5,3);
                    line(c,13,3,13,9,19,9); line(c,9,13,15,13); line(c,9,17,13,17);
            }
            c.restore();
        }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    View item(DriveCatalog.Item file, String detail, boolean checked) {
        LinearLayout row = row();
        row.setPaddingRelative(dp(16), dp(12), dp(16), dp(12));
        row.setBackground(touch(checked ? selected : surface, 16, false));
        String kind = file.directory() ? "folder" : file.type.startsWith("image/") ? "image"
                : DriveCatalog.LINK.equals(file.type) ? "link" : "doc";
        int color = file.directory() ? secondary : file.type.contains("pdf") ? (dark ? 0xffffb4ab : 0xffb3261e)
                : file.type.contains("sheet") || "image".equals(kind) ? (dark ? 0xff6dd58c : 0xff137333) : accent;
        row.addView(icon(kind, checked ? tint : color, 0), dp(26), dp(26));
        LinearLayout fields = column();
        fields.setPaddingRelative(dp(16),0,dp(10),0);
        TextView title = text(file.title, 16, checked ? tint : ink, false);
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        fields.addView(title);
        if (!detail.isEmpty()) fields.addView(text(detail, 13, checked ? tint : secondary, false));
        row.addView(fields, new LinearLayout.LayoutParams(0, -2, 1));
        ImageView mark = icon(checked ? "check" : "", checked ? onAccent : Color.TRANSPARENT, 2);
        mark.setBackground(shape(checked ? accent : Color.TRANSPARENT, 13, !checked));
        if (!file.directory() || checked) row.addView(mark, dp(23), dp(23));
        row.setSelected(checked);
        return row;
    }
}
