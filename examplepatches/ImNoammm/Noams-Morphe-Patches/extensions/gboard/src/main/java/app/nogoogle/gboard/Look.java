package app.nogoogle.gboard;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.PathShape;
import android.util.TypedValue;
import android.widget.Button;

/** The look of the dialogs in Gboard's settings, in the phone's colors: for ours and for the voice typing panel. */
public final class Look {
    private Look() {
    }

    public static boolean night(Context c) {
        return c.getResources().getConfiguration().isNightModeActive();
    }

    public static int dp(Context c, float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    static GradientDrawable rounded(Context c, int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(c, radius));
        return shape;
    }

    /** Lines on the 24 by 24 grid of Android's icons. */
    public static ShapeDrawable lines(Context c, Path path) {
        ShapeDrawable icon = new ShapeDrawable(new PathShape(path, 24, 24));
        icon.getPaint().setStyle(Paint.Style.STROKE);
        icon.getPaint().setStrokeWidth(2);
        icon.setIntrinsicWidth(dp(c, 24));
        icon.setIntrinsicHeight(dp(c, 24));
        return icon;
    }

    public static ShapeDrawable cross(Context c) {
        Path cross = new Path();
        cross.moveTo(6, 6);
        cross.lineTo(18, 18);
        cross.moveTo(18, 6);
        cross.lineTo(6, 18);
        return lines(c, cross);
    }

    /** A dialog's background. In dark mode a gray of the phone's colors that has no name. */
    public static GradientDrawable dialog(Context c) {
        return rounded(c, night(c) ? c.getColorStateList(android.R.color.system_neutral1_600).withLStar(17).getDefaultColor()
                : Color.WHITE, 28);
    }

    /** A dialog's button. @param main the one that does it, not Cancel */
    public static void pill(Button b, boolean main) {
        Context c = b.getContext();
        boolean night = night(c);
        int background = main ? night ? android.R.color.system_accent1_200 : android.R.color.system_accent1_100
                : night ? android.R.color.system_neutral2_700 : android.R.color.system_neutral2_100;
        int text = c.getColor(main ? night ? android.R.color.system_accent1_800 : android.R.color.system_accent1_900
                : night ? android.R.color.system_neutral1_50 : android.R.color.system_neutral1_900);
        b.setBackground(new InsetDrawable(new RippleDrawable(ColorStateList.valueOf(text & 0x1FFFFFFF),
                rounded(c, c.getColor(background), 20), null), 0, dp(c, 4), 0, dp(c, 4)));
        b.setPadding(dp(c, 24), 0, dp(c, 24), 0);
        b.setTextColor(text);
        b.setAllCaps(false);
    }

    /** What a press on a button that is only an icon shows: a light circle. In a keyboard, Android's borderless style draws a dark box. */
    public static RippleDrawable press(Context c, int color) {
        RippleDrawable circle = new RippleDrawable(ColorStateList.valueOf(color & 0x1FFFFFFF), null, null);
        circle.setRadius(dp(c, 20));
        return circle;
    }
}
