package fr.josselinonduty.snapchat;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.widget.TextView;

final class Style {
    private Style() {}

    static final int YELLOW = 0xFFFFFC00;
    static final int BLUE = 0xFF0EADFF;

    // PostScript names: unlike resource names and ids, they are the same in every Snapchat build.
    static final String BOLD = "AvenirNext-Bold";
    static final String DEMI = "AvenirNext-DemiBold";
    static final String MEDIUM = "AvenirNext-Medium";
    static final String REGULAR = "AvenirNext-Regular";

    static void font(TextView view, String name) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Integer id = Fonts.ids(view.getResources()).get(name);
            if (id != null) {
                view.setTypeface(view.getResources().getFont(id));
                return;
            }
        }
        view.setTypeface(name.endsWith("Bold") ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
    }

    static GradientDrawable pill(int color, float radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
