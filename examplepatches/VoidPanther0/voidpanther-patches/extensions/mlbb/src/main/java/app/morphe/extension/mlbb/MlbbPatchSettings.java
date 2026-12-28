package app.morphe.extension.mlbb;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import java.lang.ref.WeakReference;

/**
 * Runtime switches for the client-side Mobile Legends patches.
 *
 * The four patch switches live in a private SharedPreferences file. Each
 * patched method reads its switch on every call. The "MP" button is added to
 * the Unity activity view tree, so it needs no overlay permission.
 */
public final class MlbbPatchSettings {
    private static final String PREFS_NAME = "mlbb_patch_settings";
    private static final String KEY_REFRESH_RATE = "refresh_rate";
    private static final String KEY_FIREBASE_LOGGING = "firebase_logging";
    private static final String KEY_FIREBASE_COLLECTION = "firebase_collection";
    private static final String KEY_UPDATE_PROMPT = "update_prompt";

    private static WeakReference<Activity> attachedActivity;
    private static WeakReference<View> attachedButton;

    private MlbbPatchSettings() {
    }

    private static SharedPreferences prefs(Context context) {
        Context app = context.getApplicationContext();
        if (app == null) {
            app = context;
        }
        return app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static boolean isEnabled(Context context, String key) {
        if (context == null) {
            return true;
        }
        try {
            return prefs(context).getBoolean(key, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static boolean isRefreshRateEnabled(Context context) {
        return isEnabled(context, KEY_REFRESH_RATE);
    }

    public static boolean isFirebaseLoggingBlocked(Context context) {
        return isEnabled(context, KEY_FIREBASE_LOGGING);
    }

    public static boolean isFirebaseCollectionDisabled(Context context) {
        return isEnabled(context, KEY_FIREBASE_COLLECTION);
    }

    public static boolean isUpdatePromptBlocked(Context context) {
        return isEnabled(context, KEY_UPDATE_PROMPT);
    }

    public static void attach(final Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            View oldButton = attachedButton == null ? null : attachedButton.get();
            if (attachedActivity != null && attachedActivity.get() == activity
                    && oldButton != null && oldButton.getParent() != null) {
                return;
            }

            final int size = dp(activity, 40);
            final Button button = new Button(activity);
            button.setText("MP");
            button.setContentDescription("MLBB patch settings");
            button.setTextColor(Color.WHITE);
            button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            button.setPadding(0, 0, 0, 0);
            button.setAlpha(0.82f);
            GradientDrawable background = new GradientDrawable();
            background.setShape(GradientDrawable.OVAL);
            background.setColor(0xCC101010);
            background.setStroke(dp(activity, 1), 0xFF4CAF50);
            button.setBackground(background);

            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size);
            params.gravity = Gravity.TOP | Gravity.END;
            params.setMargins(0, dp(activity, 64), dp(activity, 8), 0);

            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    showDialog(activity);
                }
            });

            activity.addContentView(button, params);
            attachedActivity = new WeakReference<Activity>(activity);
            attachedButton = new WeakReference<View>(button);
        } catch (Throwable ignored) {
        }
    }

    private static int dp(Context context, int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    private static void showDialog(final Activity activity) {
        try {
            final SharedPreferences preferences = prefs(activity);
            final String[] keys = {
                KEY_REFRESH_RATE,
                KEY_FIREBASE_LOGGING,
                KEY_FIREBASE_COLLECTION,
                KEY_UPDATE_PROMPT
            };
            final String[] labels = {
                "Unlock highest refresh rate",
                "Disable Firebase Analytics logging",
                "Disable Firebase Analytics collection",
                "Disable in-app update prompt"
            };
            final boolean[] checked = new boolean[keys.length];
            for (int i = 0; i < keys.length; i++) {
                checked[i] = preferences.getBoolean(keys[i], true);
            }

            new AlertDialog.Builder(activity)
                .setTitle("MLBB patch settings")
                .setMultiChoiceItems(labels, checked, new DialogInterface.OnMultiChoiceClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which, boolean isChecked) {
                        preferences.edit().putBoolean(keys[which], isChecked).apply();
                    }
                })
                .setPositiveButton("Close", null)
                .setNegativeButton("Reset all", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        SharedPreferences.Editor editor = preferences.edit();
                        for (String key : keys) {
                            editor.putBoolean(key, true);
                        }
                        editor.apply();
                    }
                })
                .show();
        } catch (Throwable ignored) {
        }
    }
}
