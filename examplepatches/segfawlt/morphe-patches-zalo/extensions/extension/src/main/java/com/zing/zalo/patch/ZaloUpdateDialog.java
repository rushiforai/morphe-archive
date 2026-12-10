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
            final ZaloTweaksUI.ThemePalette p = ZaloTweaksUI.ThemePalette.of(activity);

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
            bg.setColor(p.cardBg);
            bg.setCornerRadius(ZaloTweaksUI.dp(activity, 16f));
            if (p.dark) {
                bg.setStroke(1, p.border);
            }
            box.setBackground(bg);

            TextView title = new TextView(activity);
            title.setText(vi ? "Có bản cập nhật mới" : "Update available");
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            title.setTextColor(p.title);
            box.addView(title);

            // Version transition pill
            LinearLayout badgeRow = new LinearLayout(activity);
            badgeRow.setOrientation(LinearLayout.HORIZONTAL);
            badgeRow.setPadding(0, ZaloTweaksUI.dp(activity, 8f), 0, ZaloTweaksUI.dp(activity, 14f));

            TextView versionPill = new TextView(activity);
            versionPill.setText("v" + ZaloUpdateChecker.normalizeVersion(installed)
                + "  \u2192  v" + release.version);
            versionPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            versionPill.setTypeface(Typeface.DEFAULT_BOLD);
            versionPill.setTextColor(p.pillFg);
            versionPill.setPadding(
                ZaloTweaksUI.dp(activity, 10f),
                ZaloTweaksUI.dp(activity, 4f),
                ZaloTweaksUI.dp(activity, 10f),
                ZaloTweaksUI.dp(activity, 4f)
            );
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setColor(p.pillBg);
            pillBg.setCornerRadius(ZaloTweaksUI.dp(activity, 12f));
            versionPill.setBackground(pillBg);
            badgeRow.addView(versionPill);
            box.addView(badgeRow);

            // Changelog surface
            LinearLayout notesCard = new LinearLayout(activity);
            notesCard.setOrientation(LinearLayout.VERTICAL);
            notesCard.setPadding(
                ZaloTweaksUI.dp(activity, 12f),
                ZaloTweaksUI.dp(activity, 10f),
                ZaloTweaksUI.dp(activity, 12f),
                ZaloTweaksUI.dp(activity, 10f)
            );
            GradientDrawable notesBg = new GradientDrawable();
            notesBg.setColor(p.subtleBg);
            notesBg.setCornerRadius(ZaloTweaksUI.dp(activity, 10f));
            notesCard.setBackground(notesBg);

            final ScrollView scroll = new ScrollView(activity);
            final int maxScrollH = Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.34f);
            scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ));

            TextView notesView = new TextView(activity);
            String notes = formatNotes(release.notes);
            notesView.setText(notes.isEmpty()
                ? (vi ? "Cải thiện độ ổn định và tương thích." : "Stability and compatibility improvements.")
                : notes);
            notesView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            notesView.setTextColor(notes.isEmpty() ? p.muted : p.body);
            notesView.setLineSpacing(0f, 1.3f);
            scroll.addView(notesView);
            notesCard.addView(scroll);

            box.addView(notesCard);
            scroll.post(new Runnable() {
                @Override
                public void run() {
                    if (scroll.getHeight() > maxScrollH) {
                        scroll.getLayoutParams().height = maxScrollH;
                        scroll.requestLayout();
                    }
                }
            });

            // Primary CTA
            Button viewBtn = ZaloTweaksUI.makeRoundedButton(
                activity,
                vi ? "Xem bản phát hành" : "View release",
                p.accent,
                Color.WHITE,
                22f
            );
            viewBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            viewBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openUrl(v.getContext(), release.releaseUrl, vi);
                    dialog.dismiss();
                }
            });
            LinearLayout.LayoutParams viewLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ZaloTweaksUI.dp(activity, 42f)
            );
            viewLp.topMargin = ZaloTweaksUI.dp(activity, 16f);
            box.addView(viewBtn, viewLp);

            // Secondary row (two balanced buttons, never cramped)
            LinearLayout secondaryRow = new LinearLayout(activity);
            secondaryRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams secRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            secRowLp.topMargin = ZaloTweaksUI.dp(activity, 8f);

            Button skipBtn = ZaloTweaksUI.makeRoundedButton(
                activity,
                vi ? "Bỏ qua bản này" : "Skip version",
                p.btnMutedBg,
                p.btnMutedFg,
                20f
            );
            skipBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            skipBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ZaloUpdateChecker.skipVersion(v.getContext(), release.version);
                    dialog.dismiss();
                }
            });
            LinearLayout.LayoutParams skipLp = new LinearLayout.LayoutParams(
                0,
                ZaloTweaksUI.dp(activity, 38f),
                1.0f
            );
            skipLp.rightMargin = ZaloTweaksUI.dp(activity, 8f);
            secondaryRow.addView(skipBtn, skipLp);

            Button laterBtn = ZaloTweaksUI.makeRoundedButton(
                activity,
                vi ? "Để sau" : "Later",
                p.btnMutedBg,
                p.btnMutedFg,
                20f
            );
            laterBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            laterBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });
            LinearLayout.LayoutParams laterLp = new LinearLayout.LayoutParams(
                0,
                ZaloTweaksUI.dp(activity, 38f),
                1.0f
            );
            secondaryRow.addView(laterBtn, laterLp);

            box.addView(secondaryRow, secRowLp);
            dialog.setContentView(box);
            dialog.show();

            Window win = dialog.getWindow();
            if (win != null) {
                int maxW = Math.round(activity.getResources().getDisplayMetrics().widthPixels * 0.90f);
                win.setLayout(maxW, WindowManager.LayoutParams.WRAP_CONTENT);
                win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                win.setGravity(Gravity.CENTER);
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
            ZaloTweaksUI.showShortToast(
                ctx,
                vi ? "Không mở được trình duyệt" : "Could not open browser"
            );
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
        String[] lines = trimmed
            .replace("\r\n", "\n")
            .replaceAll("\\[([^\\]]+)\\]\\([^)]+\\)", "$1")
            .replace("**", "")
            .replace("`", "")
            .split("\n");
        StringBuilder out = new StringBuilder();
        for (String line : lines) {
            String s = line.trim();
            if (s.isEmpty()) {
                continue;
            }
            if (s.startsWith("### ") || s.startsWith("## ") || s.startsWith("# ")) {
                s = s.replaceFirst("^#+\\s*", "");
            } else if (s.startsWith("- ") || s.startsWith("* ")) {
                s = "\u2022 " + s.substring(2).trim();
            }
            if (out.length() > 0) {
                out.append('\n');
            }
            out.append(s);
        }
        return out.toString();
    }
}
