package com.zing.zalo.patch;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Dialog presenting available patch bundle updates and changelog. */
final class ZaloUpdateDialog {
    private ZaloUpdateDialog() {
    }

    static void show(final Activity activity, final String installed, final ZaloUpdateChecker.Release release) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || release == null) {
            return;
        }
        try {
            final boolean vi = ZaloTweaksUI.isVietnamese(activity);
            final boolean dark = ZaloTweaksUI.isDarkMode(activity);
            final int bgColor = dark ? 0xFF1F1F1F : 0xFFFFFFFF;
            final int titleColor = dark ? 0xFFF3F4F6 : 0xFF111827;
            final int bodyColor = dark ? 0xFFD1D5DB : 0xFF374151;
            final int mutedColor = dark ? 0xFF9CA3AF : 0xFF6B7280;
            final int btnMutedBg = dark ? 0xFF2D2D2D : 0xFFE5E7EB;
            final int btnMutedFg = dark ? 0xFFE5E7EB : 0xFF1F2937;
            final int accentBlue = 0xFF0068FF;

            final Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);

            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(
                ZaloTweaksUI.dp(activity, 20f),
                ZaloTweaksUI.dp(activity, 20f),
                ZaloTweaksUI.dp(activity, 20f),
                ZaloTweaksUI.dp(activity, 16f)
            );
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(bgColor);
            bg.setCornerRadius(ZaloTweaksUI.dp(activity, 14f));
            box.setBackground(bg);

            TextView title = new TextView(activity);
            title.setText(vi ? "Có bản vá mới" : "New patch version");
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            title.setTextColor(titleColor);
            box.addView(title);

            TextView versions = new TextView(activity);
            versions.setText("v" + ZaloUpdateChecker.normalizeVersion(installed)
                + " \u2192 v" + release.version);
            versions.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            versions.setTypeface(Typeface.DEFAULT_BOLD);
            versions.setTextColor(accentBlue);
            versions.setPadding(0, ZaloTweaksUI.dp(activity, 4f), 0, ZaloTweaksUI.dp(activity, 12f));
            box.addView(versions);

            ScrollView scroll = new ScrollView(activity);
            LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            int maxScrollH = Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.38f);
            scroll.setLayoutParams(scrollLp);

            TextView notesView = new TextView(activity);
            String notes = formatNotes(release.notes);
            notesView.setText(notes.isEmpty()
                ? (vi ? "Không có ghi chú phát hành." : "No release notes provided.")
                : notes);
            notesView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            notesView.setTextColor(notes.isEmpty() ? mutedColor : bodyColor);
            notesView.setLineSpacing(0f, 1.25f);
            scroll.addView(notesView);

            box.addView(scroll);
            scroll.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
            scroll.post(new Runnable() {
                @Override
                public void run() {
                    if (scroll.getHeight() > maxScrollH) {
                        scroll.getLayoutParams().height = maxScrollH;
                        scroll.requestLayout();
                    }
                }
            });

            LinearLayout actions = new LinearLayout(activity);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setGravity(Gravity.END);
            actions.setPadding(0, ZaloTweaksUI.dp(activity, 16f), 0, 0);

            Button skipBtn = ZaloTweaksUI.makeRoundedButton(activity, vi ? "Bỏ qua" : "Skip", btnMutedBg, btnMutedFg, 19f);
            skipBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ZaloUpdateChecker.skipVersion(v.getContext(), release.version);
                    dialog.dismiss();
                }
            });
            LinearLayout.LayoutParams skipLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ZaloTweaksUI.dp(activity, 38f)
            );
            skipLp.rightMargin = ZaloTweaksUI.dp(activity, 8f);
            actions.addView(skipBtn, skipLp);

            Button laterBtn = ZaloTweaksUI.makeRoundedButton(activity, vi ? "Để sau" : "Later", btnMutedBg, btnMutedFg, 19f);
            laterBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });
            LinearLayout.LayoutParams laterLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ZaloTweaksUI.dp(activity, 38f)
            );
            laterLp.rightMargin = ZaloTweaksUI.dp(activity, 8f);
            actions.addView(laterBtn, laterLp);

            Button viewBtn = ZaloTweaksUI.makeRoundedButton(
                activity,
                vi ? "Xem bản phát hành" : "View release",
                accentBlue,
                Color.WHITE,
                19f
            );
            viewBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openUrl(v.getContext(), release.releaseUrl, vi);
                    dialog.dismiss();
                }
            });
            actions.addView(viewBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ZaloTweaksUI.dp(activity, 38f)
            ));

            box.addView(actions);
            dialog.setContentView(box);
            dialog.show();

            Window win = dialog.getWindow();
            if (win != null) {
                int maxW = Math.round(activity.getResources().getDisplayMetrics().widthPixels * 0.90f);
                win.setLayout(maxW, WindowManager.LayoutParams.WRAP_CONTENT);
                win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }
        } catch (Throwable t) {
            ZaloBugLog.e("ZaloUpdateDialog", "show failed", t);
        }
    }

    private static void openUrl(Context ctx, String url, boolean vi) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (Throwable t) {
            ZaloBugLog.e("ZaloUpdateDialog", "openUrl failed", t);
            Toast.makeText(
                ctx,
                vi ? "Không mở được trình duyệt" : "Could not open browser",
                Toast.LENGTH_SHORT
            ).show();
        }
    }

    private static String formatNotes(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        // Keep changelog compact and clean in plain TextView.
        return trimmed
            .replaceAll("\\[([^\\]]+)\\]\\([^)]+\\)", "$1")
            .replace("## ", "")
            .replace("### ", "");
    }
}
