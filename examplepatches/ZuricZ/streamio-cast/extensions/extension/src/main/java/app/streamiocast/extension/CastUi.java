package app.streamiocast.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

/**
 * Look and building blocks of the cast screens, in Stremio's style: its colors, its Plus Jakarta
 * Sans font and its icons when the app has them. Framework views only: the patched app has none of
 * the libraries' layouts or styles.
 */
final class CastUi {
    /** Stremio's accent purple. */
    static final int ACCENT = 0xFF7B5BF5;
    static final int BACKGROUND = 0xFF0C0B11;
    static final int CARD = 0xFF1E1C26;
    static final int TEXT = 0xFFFFFFFF;
    static final int TEXT_DIM = 0x99FFFFFF;
    static final int FAINT = 0x1FFFFFFF;
    private static final int RIPPLE = 0x33FFFFFF;

    private static Typeface regular;
    private static Typeface bold;

    private CastUi() {
    }

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    static TextView text(Context context, int sp, int color, boolean bold) {
        TextView view = new TextView(context);
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setTypeface(font(context, bold));
        return view;
    }

    private static synchronized Typeface font(Context context, boolean isBold) {
        if (regular == null) {
            regular = appFont(context, "plusjakartasans_medium", Typeface.DEFAULT);
            bold = appFont(context, "plusjakartasans_bold", Typeface.DEFAULT_BOLD);
        }
        return isBold ? bold : regular;
    }

    private static Typeface appFont(Context context, String name, Typeface fallback) {
        try {
            int id = context.getResources().getIdentifier(name, "font", context.getPackageName());
            if (id != 0) return context.getResources().getFont(id);
        } catch (RuntimeException e) {
            Log.w(CastHook.TAG, "Font " + name + " failed", e);
        }
        return fallback;
    }

    /** A drawable of the app (Stremio's or one the patch added) by name, or 0. */
    static int drawable(Context context, String name) {
        return context.getResources().getIdentifier(name, "drawable", context.getPackageName());
    }

    /** Shows the app's drawable [name], or nothing if it is missing. @return Whether it was found. */
    static boolean setIcon(ImageView view, String name) {
        int id = drawable(view.getContext(), name);
        if (id != 0) {
            try {
                view.setImageResource(id);
                return true;
            } catch (RuntimeException e) {
                Log.w(CastHook.TAG, "Icon " + name + " failed", e);
            }
        }
        view.setImageDrawable(null);
        return false;
    }

    static ImageView icon(Context context, String name, int tint) {
        ImageView view = new ImageView(context);
        view.setScaleType(ImageView.ScaleType.FIT_CENTER);
        view.setImageTintList(ColorStateList.valueOf(tint));
        setIcon(view, name);
        return view;
    }

    static GradientDrawable rounded(int color, float radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    static GradientDrawable circle(int color) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(color);
        return shape;
    }

    /** The touch feedback of the cast screens, over [content], clipped to [mask] (null: content). */
    static RippleDrawable ripple(Drawable content, Drawable mask) {
        return new RippleDrawable(ColorStateList.valueOf(RIPPLE), content, mask);
    }

    /** A text button in the accent color, like a dialog's. */
    static TextView textButton(Context context, String label, View.OnClickListener click) {
        TextView view = text(context, 14, ACCENT, true);
        view.setText(label);
        view.setGravity(Gravity.CENTER);
        view.setMinHeight(dp(context, 48));
        view.setPadding(dp(context, 12), 0, dp(context, 12), 0);
        view.setBackground(ripple(null, rounded(Color.WHITE, dp(context, 20))));
        view.setOnClickListener(click);
        return view;
    }

    /** A card of the cast screens: rounded, on [CARD]. */
    static void styleCard(View view) {
        view.setBackground(rounded(CARD, dp(view.getContext(), 24)));
        view.setClipToOutline(true);
    }

    /** A dialog that shows [content] as a card, at most 400 dp wide. */
    static Dialog dialog(Activity activity, View content) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(content);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = Math.min(activity.getResources().getDisplayMetrics().widthPixels - dp(activity, 32), dp(activity, 400));
            window.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT);
        }
        return dialog;
    }
}
