/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
*/


package app.morphe.extension.instagram.patches;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Calendar;

import app.morphe.extension.instagram.constants.Constants;
import app.morphe.extension.instagram.constants.UI;
import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

@SuppressWarnings("unused")
public class WelcomeMessage {

    static final String NEW_YEAR_2027_PREF_KEY = "new_year_2027_shown";
    static final String NEW_YEAR_2027_TITLE = "Happy New Year 2027!";
    static final String NEW_YEAR_2027_MESSAGE =
            "Wishing you an amazing 2027 from Meloneko. Thanks for using the patch!";

    public static void openWelcomeMessage(Context context) {
        openWelcomeMessage(context, Calendar.getInstance());
    }

    static void openWelcomeMessage(Context context, Calendar now) {
        try {
            if (context == null) {
                return;
            }
            if (Pref.firstTimePiko()) {
                UI.welcomeDialogBox(context);
                return;
            }
            if (!shouldShowNewYear2027(context, now)) {
                return;
            }
            Activity activity = unwrapActivity(context);
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            showNewYear2027Dialog(activity);
            prefs(activity).edit().putBoolean(NEW_YEAR_2027_PREF_KEY, true).apply();
        } catch (Exception ex) {
            Logger.printException(() -> "openWelcomeMessage failure", ex);
        }
    }

    static boolean isNewYear2027(int year, int month, int dayOfMonth) {
        return year == 2027 && month == Calendar.JANUARY && dayOfMonth == 1;
    }

    static boolean shouldShowNewYear2027(Context context, Calendar now) {
        if (context == null || now == null) {
            return false;
        }
        if (!isNewYear2027(
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)
        )) {
            return false;
        }
        if (Pref.firstTimePiko()) {
            return false;
        }
        return !prefs(context).getBoolean(NEW_YEAR_2027_PREF_KEY, false);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(Constants.SHARED_PREF_NAME, Context.MODE_PRIVATE);
    }

    private static Activity unwrapActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }

    private static void showNewYear2027Dialog(Activity activity) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        Context dialogContext = builder.getContext();

        int padH = dp(dialogContext, 24);
        int padTop = dp(dialogContext, 24);
        int padBottom = dp(dialogContext, 8);

        LinearLayout container = new LinearLayout(dialogContext);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER_HORIZONTAL);
        container.setPadding(padH, padTop, padH, padBottom);

        Drawable logo = loadLogo(dialogContext);
        if (logo != null) {
            ImageView icon = new ImageView(dialogContext);
            int size = dp(dialogContext, 56);
            icon.setImageDrawable(logo);
            icon.setScaleType(ImageView.ScaleType.CENTER_CROP);
            float radius = dp(dialogContext, 14);
            icon.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
                }
            });
            icon.setClipToOutline(true);
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(size, size);
            iconLp.bottomMargin = dp(dialogContext, 16);
            container.addView(icon, iconLp);
        }

        boolean dark = isDark(dialogContext);
        int titleColor = resolveTextColor(
                dialogContext,
                android.R.attr.textColorPrimary,
                dark ? 0xFFF5F5F5 : 0xFF111827
        );
        int messageColor = resolveTextColor(
                dialogContext,
                android.R.attr.textColorSecondary,
                dark ? 0xFFB0B7C3 : 0xFF4B5563
        );

        TextView title = new TextView(dialogContext);
        title.setText(NEW_YEAR_2027_TITLE);
        title.setTextColor(titleColor);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(title.getTypeface(), Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        titleLp.bottomMargin = dp(dialogContext, 10);
        container.addView(title, titleLp);

        TextView message = new TextView(dialogContext);
        message.setText(NEW_YEAR_2027_MESSAGE);
        message.setTextColor(messageColor);
        message.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        message.setGravity(Gravity.CENTER);
        message.setLineSpacing(dp(dialogContext, 2), 1.0f);
        container.addView(message, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        AlertDialog dialog = builder
                .setView(container)
                .setCancelable(true)
                .setPositiveButton("OK", null)
                .create();
        dialog.setCanceledOnTouchOutside(true);
        dialog.show();
    }

    private static Drawable loadLogo(Context context) {
        try {
            int resId = ResourceUtils.getIdentifier(ResourceType.DRAWABLE, "meloneko_logo");
            if (resId != 0) {
                return context.getDrawable(resId);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static int resolveTextColor(Context context, int attr, int fallback) {
        try {
            TypedArray a = context.obtainStyledAttributes(new int[]{attr});
            try {
                int color = a.getColor(0, fallback);
                if (Color.alpha(color) > 0) {
                    return color;
                }
            } finally {
                a.recycle();
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private static boolean isDark(Context context) {
        int night = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return night == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
