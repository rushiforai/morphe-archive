package app.template.extension;

import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

/** Messages and dialogs in the phone's Material You colors. */
public final class Popups {
    private Popups() {}

    public static Toast makeText(Context context, int text, int duration) {
        return makeText(context, context.getResources().getText(text), duration);
    }

    /** Takes the place of Toast.makeText, whose message carries the app's icon. */
    public static Toast makeText(Context context, CharSequence text, int duration) {
        ActivityManager.RunningAppProcessInfo me = new ActivityManager.RunningAppProcessInfo();
        ActivityManager.getMyMemoryState(me);
        // Android drops custom messages from apps in the background.
        if (me.importance != ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND) {
            return Toast.makeText(context, text, duration);
        }
        float dp = context.getResources().getDisplayMetrics().density;
        boolean night = Reflect.night(context);
        TextView view = new TextView(context);
        view.setId(android.R.id.message);
        view.setText(text);
        view.setTextSize(14);
        view.setTextColor(Reflect.system(context, night ? "system_accent1_100"
                : "system_accent1_900", night ? 0xFFEADDFF : 0xFF21005D));
        view.setPadding((int) (20 * dp), (int) (12 * dp), (int) (20 * dp), (int) (12 * dp));
        GradientDrawable back = new GradientDrawable();
        back.setColor(Reflect.system(context, night ? "system_accent2_800"
                : "system_accent2_100", night ? 0xFF332D41 : 0xFFE8DEF8));
        back.setCornerRadius(24 * dp);
        view.setBackground(back);
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                v.setScaleX(0.8f);
                v.setScaleY(0.8f);
                v.animate().scaleX(1).scaleY(1).setDuration(300)
                        .setInterpolator(new OvershootInterpolator(2));
            }

            @Override
            public void onViewDetachedFromWindow(View v) {}
        });
        Toast toast = new Toast(context);
        toast.setView(view);
        toast.setDuration(duration);
        return toast;
    }

    static void show(AlertDialog dialog) {
        dialog.show();
        Context context = dialog.getContext();
        float dp = context.getResources().getDisplayMetrics().density;
        GradientDrawable back = new GradientDrawable();
        back.setColor(FirefoxMods.surfaceOf(context));
        back.setCornerRadius(28 * dp);
        dialog.getWindow().setBackgroundDrawable(new InsetDrawable(back, (int) (16 * dp)));
        int accent = Reflect.system(context, Reflect.night(context)
                ? "system_accent1_200" : "system_accent1_600", 0xFF7B61FF);
        for (int which : new int[] {AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE}) {
            Button button = dialog.getButton(which);
            if (button != null) button.setTextColor(accent);
        }
    }
}
