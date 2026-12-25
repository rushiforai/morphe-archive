package app.purepatches.extension;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;

public final class SettingsEntry {
    private static final String TAG = "victorshx_patches_entry";

    private SettingsEntry() {
    }

    public static void install(final View root) {
        if (root == null) {
            return;
        }
        Prefs.setContext(root.getContext());
        root.post(new Runnable() {
            @Override
            public void run() {
                final Context context = root.getContext();
                if (context == null) {
                    return;
                }
                if (!(root.getParent() instanceof ViewGroup)) {
                    return;
                }
                ViewGroup parent = (ViewGroup) root.getParent();
                if (parent.findViewWithTag(TAG) != null) {
                    return;
                }
                Button button = new Button(context);
                button.setTag(TAG);
                button.setText("Victorshx Patches");
                button.setTextSize(12f);
                button.setAllCaps(false);
                button.setTextColor(Color.WHITE);
                button.setPadding(dp(context, 14), dp(context, 8), dp(context, 14), dp(context, 8));
                button.setBackgroundColor(0xCC2A2A2A);
                button.setElevation(dp(context, 4));
                button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(context, SettingsActivity.class);
                        if (!(context instanceof Activity)) {
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        }
                        context.startActivity(intent);
                    }
                });
                if (parent instanceof FrameLayout) {
                    FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                    params.gravity = Gravity.TOP | Gravity.END;
                    params.topMargin = dp(context, 56);
                    params.rightMargin = dp(context, 12);
                    parent.addView(button, params);
                } else {
                    parent.addView(button);
                }
            }
        });
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
