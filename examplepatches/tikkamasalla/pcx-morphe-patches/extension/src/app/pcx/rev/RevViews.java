package app.pcx.rev;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

/** Small building blocks of the reviews UI: night-aware colours, dp helper, rounded backgrounds, a star row. */
final class RevViews {
    private RevViews() {}

    /** Colours for one theme. Dark: sheet #1C1C1C, raised #242424, text #E6E6E6, secondary #A8A8A8 (the dark mode patch's palette); light: plain light colours. */
    static final class Theme {
        final boolean night;
        final int bg, card, text, sec, line, star, nativeStar, starOff, chipOn, chipOnText, chipOff, track, link;

        Theme(boolean n) {
            night = n;
            bg = n ? 0xFF1C1C1C : 0xFFFFFFFF;
            card = n ? 0xFF242424 : 0xFFF4F4F5;
            text = n ? 0xFFE6E6E6 : 0xFF1F1F1F;
            sec = n ? 0xFFA8A8A8 : 0xFF5F6368;
            line = n ? 0xFF3A3A3A : 0xFFE1E1E3;
            star = 0xFFF5A623;
            nativeStar = n ? 0xFFF5A623 : 0xFFD57F07;
            starOff = n ? 0xFF4A4A4A : 0xFFD0D0D4;
            chipOn = n ? 0xFFE6E6E6 : 0xFF1F1F1F;
            chipOnText = n ? 0xFF1E1E1E : 0xFFFFFFFF;
            chipOff = n ? 0xFF242424 : 0xFFEDEDEF;
            track = n ? 0xFF3A3A3A : 0xFFE6E6E8;
            link = n ? 0xFF8AB4F8 : 0xFF1A5FB4;
        }
    }

    private static java.lang.reflect.Method darkNight;
    private static boolean darkLooked;

    /** The app's effective night mode: the dark mode patch's own answer (in-app Auto/Light/Dark), else the activity's configuration. */
    static Theme theme(Context c) {
        boolean n = false;
        try {
            if (!darkLooked) {
                darkLooked = true;
                try {
                    darkNight = Class.forName("app.pcx.ext.PcxDarkTheme").getMethod("night");
                } catch (Throwable ignored) {
                }
            }
            if (darkNight != null) n = (Boolean) darkNight.invoke(null);
            else n = (c.getResources().getConfiguration().uiMode & 0x30) == 0x20;
        } catch (Throwable ignored) {
        }
        return new Theme(n);
    }

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static Activity activity(Context c) {
        while (c instanceof ContextWrapper) {
            if (c instanceof Activity) return (Activity) c;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return null;
    }

    static GradientDrawable round(int color, float radiusPx) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radiusPx);
        return g;
    }

    static GradientDrawable roundStroke(int color, int stroke, int strokePx, float radiusPx) {
        GradientDrawable g = round(color, radiusPx);
        g.setStroke(strokePx, stroke);
        return g;
    }

    /** Five stars in a row, the first `rating` of them filled (fractions clip the last one). */
    static final class Stars extends View {
        private final Paint on = new Paint(Paint.ANTI_ALIAS_FLAG), off = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path star = new Path();
        private final int size, gap;
        private final double rating;

        Stars(Context c, int sizePx, int gapPx, double rating, int onColor, int offColor) {
            super(c);
            size = sizePx;
            gap = gapPx;
            this.rating = rating;
            on.setColor(onColor);
            off.setColor(offColor);
            double r = size / 2.0, ri = r * 0.42;
            for (int i = 0; i < 10; i++) {
                double a = -Math.PI / 2 + i * Math.PI / 5, rr = i % 2 == 0 ? r : ri;
                float x = (float) (r + rr * Math.cos(a)), y = (float) (r + rr * Math.sin(a) + r * 0.06);
                if (i == 0) star.moveTo(x, y); else star.lineTo(x, y);
            }
            star.close();
        }

        @Override protected void onMeasure(int w, int h) {
            setMeasuredDimension(5 * size + 4 * gap, size);
        }

        @Override protected void onDraw(Canvas cv) {
            for (int i = 0; i < 5; i++) {
                float left = i * (size + gap);
                cv.save();
                cv.translate(left, 0);
                cv.drawPath(star, off);
                double f = Math.max(0, Math.min(1, rating - i));
                if (f > 0) {
                    cv.save();
                    cv.clipRect(0, 0, (float) (size * f), size);
                    cv.drawPath(star, on);
                    cv.restore();
                }
                cv.restore();
            }
        }
    }

    /** "Sep 3, 2025" from a time in milliseconds (UTC); empty when unknown. */
    static String date(long ms) {
        if (ms <= 0) return "";
        java.util.Calendar c = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"));
        c.setTimeInMillis(ms);
        String[] mo = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        return mo[c.get(java.util.Calendar.MONTH)] + " " + c.get(java.util.Calendar.DAY_OF_MONTH) + ", " + c.get(java.util.Calendar.YEAR);
    }

    static String firstName(String nick) {
        if (nick == null) return "";
        String n = nick.trim();
        if (n.isEmpty()) return "";
        int sp = n.indexOf(' ');
        if (sp > 0) n = n.substring(0, sp);
        return Character.toUpperCase(n.charAt(0)) + n.substring(1);
    }


    static String count(int n) {
        return n == 1 ? "1 review" : String.format(java.util.Locale.CANADA, "%,d reviews", n);
    }
}
