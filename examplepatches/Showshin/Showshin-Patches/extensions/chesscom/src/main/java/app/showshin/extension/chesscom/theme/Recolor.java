package app.showshin.extension.chesscom.theme;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

import app.showshin.extension.chesscom.Utils;

/**
 * The older (View-based) screens: their accent greens come from fixed resources, so the custom
 * accent colour is applied to the views themselves as they lay out.
 */
public final class Recolor {
    private Recolor() {}

    /** Called for every activity of the app as it is created. */
    public static void onActivityCreated(Activity activity) {
        if (!Accent.enabled()) return;
        try {
            Window window = activity.getWindow();
            if (window == null) return;
            View decor = window.getDecorView();
            final boolean[] pending = {false};
            final Runnable pass = () -> {
                pending[0] = false;
                recolor(decor);
            };
            decor.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
                if (pending[0]) return;
                pending[0] = true;
                decor.post(pass);
            });
        } catch (Throwable throwable) {
            Utils.logError("Recolouring failed", throwable);
        }
    }

    private static ColorStateList map(ColorStateList list) {
        if (list == null) return null;
        int color = list.getDefaultColor();
        int mapped = Accent.legacy(color);
        return mapped == color ? null : ColorStateList.valueOf(mapped);
    }

    private static void recolor(View view) {
        // Compose screens are already themed via Accent tokens; skip walking them.
        if (view.getClass().getName().contains("ComposeView")) return;
        Drawable background = view.getBackground();
        if (background instanceof ColorDrawable) {
            int color = ((ColorDrawable) background).getColor();
            int mapped = Accent.legacy(color);
            if (mapped != color) ((ColorDrawable) background).setColor(mapped);
        } else if (background instanceof GradientDrawable && Build.VERSION.SDK_INT >= 24) {
            ColorStateList replaced = map(((GradientDrawable) background).getColor());
            if (replaced != null) ((GradientDrawable) background.mutate()).setColor(replaced);
        }
        ColorStateList tint = map(view.getBackgroundTintList());
        if (tint != null) view.setBackgroundTintList(tint);
        if (view instanceof TextView) {
            TextView text = (TextView) view;
            int color = text.getCurrentTextColor();
            int mapped = Accent.legacy(color);
            if (mapped != color) text.setTextColor(mapped);
        } else if (view instanceof ImageView) {
            ColorStateList imageTint = map(((ImageView) view).getImageTintList());
            if (imageTint != null) ((ImageView) view).setImageTintList(imageTint);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) recolor(group.getChildAt(i));
        }
    }
}
