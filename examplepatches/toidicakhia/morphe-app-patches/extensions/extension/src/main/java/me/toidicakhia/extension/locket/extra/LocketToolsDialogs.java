/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Log viewer, Celeb finder, and Friend info lookup dialogs.

package me.toidicakhia.extension.locket.extra;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.friends.LocketCelebFinder;
import me.toidicakhia.extension.locket.friends.LocketUsernameLookup;
import me.toidicakhia.extension.patchesmenu.SettingsStyle;

final class LocketToolsDialogs {

    private LocketToolsDialogs() {
    }

    static void showLogs(Activity activity, SettingsStyle style) {
        Dialog logsDialog = new Dialog(activity, android.R.style.Theme_Material_NoActionBar);
        logsDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        logsDialog.setCanceledOnTouchOutside(true);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(
                style.dp(24),
                style.dp(24),
                style.dp(24),
                style.dp(12)
        );
        content.setBackground(style.rounded(style.cardSurface, SettingsStyle.CARD_RADIUS_DP));

        TextView title = style.text("Debug logs", 20f, style.primaryText, style.mediumTypeface);
        SettingsStyle.markHeading(title);
        content.addView(title);

        TextView hint = style.text(
                "Extension messages are saved. Recent process logcat, including native "
                        + "libraries, is added when you open this screen.",
                14f,
                style.secondaryText,
                null
        );
        hint.setPadding(0, style.dp(6), 0, style.dp(12));
        content.addView(hint);

        TextView logText = style.text(
                LocketLogger.getLogText(),
                12f,
                style.primaryText,
                Typeface.MONOSPACE
        );
        logText.setTextIsSelectable(true);
        logText.setPadding(style.dp(12), style.dp(12), style.dp(12), style.dp(12));
        logText.setBackground(style.rounded(0x22000000, 12));
        logText.setContentDescription("Locket Extra debug logs");

        ScrollView logScroll = new ScrollView(activity);
        logScroll.setFillViewport(true);
        logScroll.addView(logText, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        int logHeight = Math.min(
                style.dp(380),
                Math.max(
                        style.dp(200),
                        Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.4f)
                )
        );
        content.addView(logScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                logHeight
        ));

        LinearLayout actions = new LinearLayout(activity);
        actions.setGravity(Gravity.END);
        actions.setOrientation(LinearLayout.HORIZONTAL);

        final boolean[] cleared = {false};
        TextView clear = style.text("Clear", 14f, style.secondaryText, style.mediumTypeface);
        clear.setPadding(style.dp(16), style.dp(12), style.dp(16), style.dp(12));
        clear.setBackground(style.ripple(SettingsStyle.CARD_RADIUS_DP));
        clear.setOnClickListener(view -> {
            cleared[0] = true;
            LocketLogger.clear();
            logText.setText(LocketLogger.getLogText());
            Toast.makeText(activity, "Logs cleared", Toast.LENGTH_SHORT).show();
        });
        actions.addView(clear);

        TextView copy = style.text("Copy", 14f, style.secondaryText, style.mediumTypeface);
        copy.setPadding(style.dp(16), style.dp(12), style.dp(16), style.dp(12));
        copy.setBackground(style.ripple(SettingsStyle.CARD_RADIUS_DP));
        copy.setOnClickListener(view -> copyLogs(activity));
        actions.addView(copy);

        TextView close = style.text("Close", 14f, style.accent, style.mediumTypeface);
        close.setPadding(style.dp(16), style.dp(12), style.dp(16), style.dp(12));
        close.setBackground(style.ripple(SettingsStyle.CARD_RADIUS_DP));
        close.setOnClickListener(view -> logsDialog.dismiss());
        actions.addView(close);

        content.addView(actions);
        logsDialog.setContentView(content);
        LocketExtraDialog.styleDialog(activity, logsDialog);
        logsDialog.show();
        logScroll.post(() -> logScroll.fullScroll(View.FOCUS_DOWN));

        new Thread(() -> {
            String nativeLog = LocketLogger.captureRecentLogcat(500);
            activity.runOnUiThread(() -> {
                if (cleared[0] || activity.isFinishing() || activity.isDestroyed()
                        || !logsDialog.isShowing()) {
                    return;
                }
                String sanitizedNativeLog = LocketLogger.sanitize(nativeLog);
                String current = logText.getText().toString();
                logText.setText(current
                        + "\n\n=== Recent process logcat (native included) ===\n"
                        + (sanitizedNativeLog.isEmpty() ? "No logcat output." : sanitizedNativeLog));
                logScroll.post(() -> logScroll.fullScroll(View.FOCUS_DOWN));
            });
        }, "LocketLogcat").start();
    }

    private static void copyLogs(Activity activity) {
        ClipboardManager clipboard = activity.getSystemService(ClipboardManager.class);
        if (clipboard == null) {
            Toast.makeText(activity, "Couldn't access the clipboard.", Toast.LENGTH_SHORT).show();
            return;
        }
        clipboard.setPrimaryClip(ClipData.newPlainText(
                "Locket Extra logs",
                LocketLogger.sanitize(LocketLogger.getLogText())
        ));
        Toast.makeText(activity, "Logs copied", Toast.LENGTH_SHORT).show();
    }

    static void showCelebFinder(Activity activity, SettingsStyle style) {
        Dialog dialog = new Dialog(activity, android.R.style.Theme_Material_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(style.dp(24), style.dp(24), style.dp(24), style.dp(16));
        content.setBackground(style.rounded(style.cardSurface, SettingsStyle.CARD_RADIUS_DP));

        TextView title = style.text("Celeb finder", 22f, style.primaryText, style.mediumTypeface);
        content.addView(title);

        TextView hint = style.text(
                "Enter a celebrity's Locket @username. Locket will open their public invite.",
                14f,
                style.secondaryText,
                null
        );
        hint.setPadding(0, style.dp(6), 0, style.dp(16));
        content.addView(hint);

        EditText input = new EditText(activity);
        input.setHint("@username");
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setTextColor(style.primaryText);
        input.setHintTextColor(style.secondaryText);
        input.setBackground(style.rounded(0x22FFFFFF, 12));
        input.setPadding(style.dp(14), style.dp(12), style.dp(14), style.dp(12));
        content.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        TextView status = style.text("", 14f, style.secondaryText, null);
        status.setPadding(0, style.dp(12), 0, 0);
        content.addView(status);

        Button search = new Button(activity);
        search.setText("Search");
        search.setAllCaps(false);
        search.setTextColor(0xFF141414);
        search.setBackgroundTintList(ColorStateList.valueOf(style.accent));
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        searchParams.topMargin = style.dp(16);
        content.addView(search, searchParams);

        Button open = new Button(activity);
        open.setText("Open invite");
        open.setAllCaps(false);
        open.setTextColor(0xFF141414);
        open.setBackgroundTintList(ColorStateList.valueOf(style.accent));
        open.setVisibility(View.GONE);
        LinearLayout.LayoutParams openParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        openParams.topMargin = style.dp(8);
        content.addView(open, openParams);

        final String[] inviteUrl = new String[1];
        search.setOnClickListener(view -> {
            String username = input.getText().toString().trim();
            status.setText("Looking up " + (username.startsWith("@") ? username : "@" + username) + "…");
            open.setVisibility(View.GONE);
            inviteUrl[0] = null;
            LocketCelebFinder.search(username, result -> {
                if (activity.isFinishing() || activity.isDestroyed() || !dialog.isShowing()) {
                    return;
                }
                if (result.error != null) {
                    status.setText(result.error);
                    return;
                }
                if (!result.found) {
                    status.setText("No public Locket page for @" + result.username + ".");
                    return;
                }
                if (!result.celebrity) {
                    status.setText("@" + result.username + " is not a public celebrity account.");
                    return;
                }
                status.setText(result.name + " · @" + result.username);
                inviteUrl[0] = result.inviteUrl;
                open.setVisibility(View.VISIBLE);
            });
        });

        open.setOnClickListener(view -> {
            if (inviteUrl[0] == null) {
                return;
            }
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(inviteUrl[0])));
                dialog.dismiss();
            } catch (ActivityNotFoundException ignored) {
                status.setText("Couldn't open Locket's invite screen.");
            }
        });

        dialog.setContentView(content);
        LocketExtraDialog.styleDialog(activity, dialog);
        dialog.show();
    }

    static void showFriendInfo(Activity activity) {
        EditText input = new EditText(activity);
        input.setHint("@username or user id");
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        new AlertDialog.Builder(activity)
                .setTitle("Friend info")
                .setMessage("Enter a username or user id to look up.")
                .setView(input)
                .setPositiveButton("Look up", (dialog, which) -> {
                    String query = input.getText().toString().trim();
                    if (query.isEmpty()) {
                        return;
                    }
                    Toast.makeText(activity, "Looking up " + query + "…",
                            Toast.LENGTH_SHORT).show();
                    new Thread(() -> {
                        String info = LocketUsernameLookup.describeUserBlocking(query);
                        activity.runOnUiThread(() -> {
                            if (activity.isFinishing() || activity.isDestroyed()) {
                                return;
                            }
                            new AlertDialog.Builder(activity)
                                    .setTitle("Friend info")
                                    .setMessage(info)
                                    .setPositiveButton("Close", null)
                                    .show();
                        });
                    }, "locket-friend-info").start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
