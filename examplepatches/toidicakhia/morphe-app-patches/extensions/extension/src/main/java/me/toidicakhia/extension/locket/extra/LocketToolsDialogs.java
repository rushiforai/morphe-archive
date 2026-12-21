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
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.friends.LocketCelebFinder;
import me.toidicakhia.extension.locket.friends.LocketUsernameLookup;
import me.toidicakhia.extension.locket.ui.LocketAvatarDialog;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

final class LocketToolsDialogs {

    private static final int COLOR_LOG_WELL = 0xFF0E0E10;
    private static final ExecutorService FRIEND_INFO_EXECUTOR = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "LocketFriendInfo");
        t.setDaemon(true);
        return t;
    });

    private LocketToolsDialogs() {}

    static Dialog showLogs(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity)) {
            return null;
        }
        LinearLayout content = LocketUiKit.createModalBody(activity);

        TextView title = LocketUiKit.createModalTitle(activity, "Debug logs");
        content.addView(title);

        TextView hint = LocketUiKit.createModalSubtitle(
                activity,
                "Extension messages are saved locally. Recent process logcat, including native "
                        + "libraries, is added below when you open this screen.");
        hint.setPaddingRelative(0, LocketUiKit.dp(activity, 6), 0, LocketUiKit.dp(activity, 12));
        content.addView(hint);

        TextView logText = new TextView(activity);
        logText.setText(LocketLogger.getLogText());
        logText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        logText.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
        logText.setTypeface(Typeface.MONOSPACE);
        logText.setTextIsSelectable(true);
        logText.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        int pad = LocketUiKit.dp(activity, 12);
        logText.setPaddingRelative(pad, pad, pad, pad);

        ScrollView logScroll = new ScrollView(activity);
        logScroll.setFillViewport(true);
        logScroll.setBackground(LocketUiKit.roundedRect(COLOR_LOG_WELL, LocketUiKit.dp(activity, 12),
                LocketUiKit.dp(activity, 1), LocketUiKit.COLOR_STROKE));
        logScroll.setClipToOutline(true);
        logScroll.addView(logText,
                new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final boolean[] followTail = {true};
        final int bottomThresholdPx = LocketUiKit.dp(activity, 24);
        logScroll.setOnScrollChangeListener((v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            View child = logScroll.getChildAt(0);
            if (child == null) {
                followTail[0] = true;
                return;
            }
            followTail[0] = (scrollY + logScroll.getHeight()) >= (child.getBottom() - bottomThresholdPx);
        });

        int logHeight = Math.min(
                LocketUiKit.dp(activity, 380),
                Math.max(
                        LocketUiKit.dp(activity, 200),
                        Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.4f)));
        content.addView(logScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, logHeight));

        final Dialog[] logsDialogRef = new Dialog[1];
        final Dialog[] confirmDialogRef = new Dialog[1];
        final boolean[] cleared = {false};

        TextView clearBtn = LocketUiKit.buildModalButton(activity, "Clear", LocketUiKit.BUTTON_TEXT_SECONDARY, () -> {
            dismissQuietly(confirmDialogRef[0]);
            confirmDialogRef[0] = LocketUiKit.showConfirmDialog(
                    activity,
                    "Clear debug logs?",
                    "This permanently removes saved extension logs from this device.",
                    "Clear",
                    true,
                    () -> {
                        cleared[0] = true;
                        LocketLogger.clear();
                        if (logsDialogRef[0] != null && logsDialogRef[0].isShowing()) {
                            logText.setText(LocketLogger.getLogText());
                        }
                        if (LocketUiKit.isActivityAlive(activity)) {
                            Toast.makeText(activity, "Logs cleared", Toast.LENGTH_SHORT)
                                    .show();
                        }
                    });
        });

        TextView copyBtn = LocketUiKit.buildModalButton(
                activity,
                "Copy",
                LocketUiKit.BUTTON_OUTLINED,
                () -> copyTextToClipboard(
                        activity,
                        "Locket Extra logs",
                        LocketLogger.sanitize(
                                logText.getText() != null ? logText.getText().toString() : ""),
                        "Logs copied"));

        TextView closeBtn = LocketUiKit.buildModalButton(activity, "Close", LocketUiKit.BUTTON_PRIMARY, () -> {
            if (logsDialogRef[0] != null) {
                logsDialogRef[0].dismiss();
            }
        });

        LinearLayout actions = LocketUiKit.createActionBar(activity, clearBtn, copyBtn, closeBtn);
        LinearLayout.LayoutParams actLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actLp.topMargin = LocketUiKit.dp(activity, 14);
        content.addView(actions, actLp);

        Dialog logsDialog = LocketUiKit.createDarkDialog(activity, content, true);
        logsDialogRef[0] = logsDialog;
        logsDialog.setOnDismissListener(ignored -> {
            dismissQuietly(confirmDialogRef[0]);
            confirmDialogRef[0] = null;
        });
        if (!LocketUiKit.showIfAlive(activity, logsDialog)) {
            return null;
        }
        logScroll.post(() -> {
            if (followTail[0]) {
                logScroll.fullScroll(View.FOCUS_DOWN);
            }
        });

        final WeakReference<Activity> logActivityRef = new WeakReference<>(activity);
        final WeakReference<Dialog> logDialogWeak = new WeakReference<>(logsDialog);
        final WeakReference<TextView> logTextWeak = new WeakReference<>(logText);
        final WeakReference<ScrollView> logScrollWeak = new WeakReference<>(logScroll);
        Thread logcatThread = new Thread(
                () -> {
                    String nativeLog = LocketLogger.captureRecentLogcat(500);
                    Activity a = logActivityRef.get();
                    if (a == null || !LocketUiKit.isActivityAlive(a)) {
                        return;
                    }
                    a.runOnUiThread(() -> {
                        Activity uiActivity = logActivityRef.get();
                        Dialog d = logDialogWeak.get();
                        TextView tv = logTextWeak.get();
                        ScrollView sv = logScrollWeak.get();
                        if (cleared[0]
                                || uiActivity == null
                                || d == null
                                || tv == null
                                || !LocketUiKit.isActivityAlive(uiActivity)
                                || !d.isShowing()) {
                            return;
                        }
                        boolean shouldScrollToBottom = followTail[0];
                        String sanitizedNativeLog = LocketLogger.sanitize(nativeLog);
                        String current = tv.getText() != null ? tv.getText().toString() : "";
                        tv.setText(current + "\n\n=== Recent process logcat (native included) ===\n"
                                + (sanitizedNativeLog.isEmpty() ? "No logcat output." : sanitizedNativeLog));
                        if (shouldScrollToBottom && sv != null) {
                            sv.post(() -> sv.fullScroll(View.FOCUS_DOWN));
                        }
                    });
                },
                "LocketLogcat");
        logcatThread.setDaemon(true);
        logcatThread.start();
        return logsDialog;
    }

    static Dialog showCelebFinder(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity)) {
            return null;
        }
        LinearLayout content = LocketUiKit.createModalBody(activity);

        TextView title = LocketUiKit.createModalTitle(activity, "Celeb finder");
        content.addView(title);

        TextView hint = LocketUiKit.createModalSubtitle(activity,
                "Enter a celebrity's Locket @username to look up and open their public invite.");
        hint.setPaddingRelative(0, LocketUiKit.dp(activity, 6), 0, LocketUiKit.dp(activity, 14));
        content.addView(hint);

        EditText input = createSearchInput(activity, "@username");
        content.addView(
                input,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout statusRow = new LinearLayout(activity);
        statusRow.setOrientation(LinearLayout.HORIZONTAL);
        statusRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams statusRowLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusRowLp.topMargin = LocketUiKit.dp(activity, 12);

        ProgressBar spinner = createInlineSpinner(activity);
        statusRow.addView(spinner);

        TextView status = createStatusView(activity);
        statusRow.addView(status, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        content.addView(statusRow, statusRowLp);

        final Dialog[] dialogRef = new Dialog[1];
        final String[] inviteUrl = new String[1];
        final AtomicInteger requestSeq = new AtomicInteger(0);
        final Future<?>[] activeRequest = new Future<?>[1];
        final boolean[] loading = {false};

        TextView openBtn = LocketUiKit.buildModalButton(activity, "Open invite", LocketUiKit.BUTTON_PRIMARY, () -> {
            if (inviteUrl[0] == null) {
                return;
            }
            try {
                Uri uri = Uri.parse(inviteUrl[0]);
                String scheme = uri.getScheme();
                if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) {
                    status.setTextColor(LocketUiKit.COLOR_DANGER);
                    status.setText("Invalid invite link.");
                    return;
                }
                activity.startActivity(new Intent(Intent.ACTION_VIEW, uri));
                if (dialogRef[0] != null) {
                    dialogRef[0].dismiss();
                }
            } catch (ActivityNotFoundException | SecurityException ignored) {
                status.setTextColor(LocketUiKit.COLOR_DANGER);
                status.setText("Couldn't open Locket's invite screen.");
            }
        });
        openBtn.setVisibility(View.GONE);
        LinearLayout.LayoutParams openLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        openLp.topMargin = LocketUiKit.dp(activity, 14);
        content.addView(openBtn, openLp);

        final TextView[] closeOrCancelRef = new TextView[1];
        final TextView[] searchBtnRef = new TextView[1];

        Runnable cancelInFlight = () -> {
            requestSeq.incrementAndGet();
            Future<?> current = activeRequest[0];
            activeRequest[0] = null;
            if (current != null) {
                current.cancel(true);
            }
        };

        Runnable resetToIdle = () -> {
            loading[0] = false;
            spinner.setVisibility(View.GONE);
            searchBtnRef[0].setEnabled(true);
            searchBtnRef[0].setAlpha(1f);
            searchBtnRef[0].setText("Search");
            closeOrCancelRef[0].setText("Close");
        };

        Runnable runSearch = () -> {
            String raw = input.getText() != null ? input.getText().toString().trim() : "";
            if (raw.isEmpty()) {
                status.setTextColor(LocketUiKit.COLOR_DANGER);
                status.setText("Enter a Locket @username first.");
                return;
            }
            cancelInFlight.run();
            int seq = requestSeq.incrementAndGet();

            loading[0] = true;
            inviteUrl[0] = null;
            openBtn.setVisibility(View.GONE);
            LocketUiKit.applyButtonVariant(activity, searchBtnRef[0], LocketUiKit.BUTTON_PRIMARY);
            searchBtnRef[0].setEnabled(false);
            searchBtnRef[0].setAlpha(0.55f);
            searchBtnRef[0].setText("Searching\u2026");
            closeOrCancelRef[0].setText("Cancel");
            spinner.setVisibility(View.VISIBLE);
            status.setTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
            String handleDisplay = raw.startsWith("@") ? raw : "@" + raw;
            status.setText("Looking up " + handleDisplay + "\u2026");

            activeRequest[0] = LocketCelebFinder.searchCancellable(raw, result -> {
                if (seq != requestSeq.get()
                        || !LocketUiKit.isActivityAlive(activity)
                        || dialogRef[0] == null
                        || !dialogRef[0].isShowing()) {
                    return;
                }
                activeRequest[0] = null;
                resetToIdle.run();

                if (result.error != null) {
                    status.setTextColor(LocketUiKit.COLOR_DANGER);
                    status.setText(result.error);
                    return;
                }
                if (!result.found) {
                    status.setTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
                    status.setText("No public Locket page for @" + result.username + ".");
                    return;
                }
                if (!result.celebrity) {
                    status.setTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
                    status.setText("@" + result.username + " is not a public celebrity account.");
                    return;
                }
                status.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
                status.setText(result.name + " \u00B7 @" + result.username);
                inviteUrl[0] = result.inviteUrl;
                openBtn.setVisibility(View.VISIBLE);
                LocketUiKit.applyButtonVariant(activity, searchBtnRef[0], LocketUiKit.BUTTON_OUTLINED);
            });
        };

        TextView closeOrCancelBtn =
                LocketUiKit.buildModalButton(activity, "Close", LocketUiKit.BUTTON_TEXT_SECONDARY, () -> {
                    if (loading[0]) {
                        cancelInFlight.run();
                        resetToIdle.run();
                        status.setTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
                        status.setText("Search cancelled.");
                    } else if (dialogRef[0] != null) {
                        dialogRef[0].dismiss();
                    }
                });
        closeOrCancelRef[0] = closeOrCancelBtn;

        TextView searchBtn = LocketUiKit.buildModalButton(activity, "Search", LocketUiKit.BUTTON_PRIMARY, runSearch);
        searchBtnRef[0] = searchBtn;

        input.setOnEditorActionListener((v, actionId, event) -> {
            if (isSearchAction(actionId, event)) {
                if (!loading[0]) {
                    runSearch.run();
                }
                return true;
            }
            return false;
        });

        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (openBtn.getVisibility() == View.VISIBLE) {
                    inviteUrl[0] = null;
                    openBtn.setVisibility(View.GONE);
                    LocketUiKit.applyButtonVariant(activity, searchBtn, LocketUiKit.BUTTON_PRIMARY);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        LinearLayout actionBar = LocketUiKit.createActionBar(activity, closeOrCancelBtn, searchBtn);
        LinearLayout.LayoutParams barLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.topMargin = LocketUiKit.dp(activity, 16);
        content.addView(actionBar, barLp);

        Dialog dialog = LocketUiKit.createDarkDialog(activity, content, true);
        dialogRef[0] = dialog;
        dialog.setOnDismissListener(ignored -> cancelInFlight.run());
        return LocketUiKit.showIfAlive(activity, dialog) ? dialog : null;
    }

    static Dialog showFriendInfo(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity)) {
            return null;
        }
        LinearLayout content = LocketUiKit.createModalBody(activity);

        TextView title = LocketUiKit.createModalTitle(activity, "Friend info");
        content.addView(title);

        TextView subtitle = LocketUiKit.createModalSubtitle(activity,
                "Enter a Locket @username or user ID to look up profile details.");
        subtitle.setPaddingRelative(0, LocketUiKit.dp(activity, 6), 0, LocketUiKit.dp(activity, 14));
        content.addView(subtitle);

        EditText input = createSearchInput(activity, "@username or user ID");
        content.addView(
                input,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout statusRow = new LinearLayout(activity);
        statusRow.setOrientation(LinearLayout.HORIZONTAL);
        statusRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams statusRowLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusRowLp.topMargin = LocketUiKit.dp(activity, 12);

        ProgressBar spinner = createInlineSpinner(activity);
        statusRow.addView(spinner);

        TextView status = createStatusView(activity);
        statusRow.addView(status, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        content.addView(statusRow, statusRowLp);

        // Result card (revealed when lookup succeeds)
        LinearLayout resultCard = new LinearLayout(activity);
        resultCard.setOrientation(LinearLayout.VERTICAL);
        int cardPad = LocketUiKit.dp(activity, 14);
        resultCard.setPaddingRelative(cardPad, cardPad, cardPad, cardPad);
        resultCard.setBackground(LocketUiKit.roundedRect(LocketUiKit.COLOR_SURFACE, LocketUiKit.dp(activity, 12),
                LocketUiKit.dp(activity, 1), LocketUiKit.COLOR_STROKE));
        resultCard.setVisibility(View.GONE);
        LinearLayout.LayoutParams resultCardLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        resultCardLp.topMargin = LocketUiKit.dp(activity, 12);

        TextView nameView = new TextView(activity);
        nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        nameView.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
        nameView.setTypeface(LocketFonts.brandSemiBold(activity));
        nameView.setTextIsSelectable(true);
        nameView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        resultCard.addView(nameView);

        TextView handleView = new TextView(activity);
        handleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        handleView.setTextColor(LocketUiKit.COLOR_ACCENT);
        handleView.setTypeface(LocketFonts.brandMedium(activity));
        handleView.setTextIsSelectable(true);
        handleView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        handleView.setPaddingRelative(0, LocketUiKit.dp(activity, 2), 0, 0);
        resultCard.addView(handleView);

        TextView uidView = new TextView(activity);
        uidView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        uidView.setTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
        uidView.setTypeface(Typeface.MONOSPACE);
        uidView.setTextIsSelectable(true);
        uidView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        uidView.setPaddingRelative(0, LocketUiKit.dp(activity, 6), 0, 0);
        resultCard.addView(uidView);

        TextView detailsView = new TextView(activity);
        detailsView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        detailsView.setTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
        detailsView.setTypeface(LocketFonts.brandRegular(activity));
        detailsView.setLineSpacing(0f, 1.25f);
        detailsView.setTextIsSelectable(true);
        detailsView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        detailsView.setPaddingRelative(0, LocketUiKit.dp(activity, 8), 0, 0);
        resultCard.addView(detailsView);

        final LocketUsernameLookup.FriendProfile[] currentProfile = new LocketUsernameLookup.FriendProfile[1];
        final String[] currentAvatarUrl = new String[1];

        TextView viewAvatarBtn =
                LocketUiKit.buildModalButton(activity, "View avatar", LocketUiKit.BUTTON_PRIMARY, () -> {
                    if (currentAvatarUrl[0] != null) {
                        LocketAvatarDialog.showForUrl(activity, currentAvatarUrl[0]);
                    }
                });
        viewAvatarBtn.setVisibility(View.GONE);
        LinearLayout.LayoutParams avatarBtnLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        avatarBtnLp.topMargin = LocketUiKit.dp(activity, 12);
        resultCard.addView(viewAvatarBtn, avatarBtnLp);

        LinearLayout copyRow = new LinearLayout(activity);
        copyRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams copyRowLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        copyRowLp.topMargin = LocketUiKit.dp(activity, 8);

        TextView copyUidBtn = LocketUiKit.buildModalButton(activity, "Copy UID", LocketUiKit.BUTTON_OUTLINED, () -> {
            LocketUsernameLookup.FriendProfile p = currentProfile[0];
            if (p != null && !p.uid.isEmpty()) {
                copyTextToClipboard(activity, "Locket user ID", p.uid, "User ID copied");
            }
        });
        copyUidBtn.setSingleLine(false);
        LinearLayout.LayoutParams copyUidLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        copyRow.addView(copyUidBtn, copyUidLp);

        TextView copyHandleBtn =
                LocketUiKit.buildModalButton(activity, "Copy handle", LocketUiKit.BUTTON_OUTLINED, () -> {
                    LocketUsernameLookup.FriendProfile p = currentProfile[0];
                    if (p != null && !p.username.isEmpty()) {
                        copyTextToClipboard(activity, "Locket username", "@" + p.username, "Username copied");
                    }
                });
        copyHandleBtn.setSingleLine(false);
        LinearLayout.LayoutParams copyHandleLp =
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        copyHandleLp.setMarginStart(LocketUiKit.dp(activity, LocketUiKit.BUTTON_GAP_DP));
        copyRow.addView(copyHandleBtn, copyHandleLp);

        resultCard.addView(copyRow, copyRowLp);
        content.addView(resultCard, resultCardLp);

        final Dialog[] dialogRef = new Dialog[1];
        final AtomicInteger requestSeq = new AtomicInteger(0);
        final Future<?>[] activeLookup = new Future<?>[1];
        final Handler mainHandler = new Handler(Looper.getMainLooper());
        final Runnable[] activeTimeout = new Runnable[1];
        final boolean[] loading = {false};

        final TextView[] closeOrCancelRef = new TextView[1];
        final TextView[] lookupBtnRef = new TextView[1];

        Runnable cancelInFlight = () -> {
            requestSeq.incrementAndGet();
            if (activeTimeout[0] != null) {
                mainHandler.removeCallbacks(activeTimeout[0]);
                activeTimeout[0] = null;
            }
            Future<?> worker = activeLookup[0];
            activeLookup[0] = null;
            if (worker != null) {
                worker.cancel(true);
            }
        };

        Runnable resetToIdle = () -> {
            loading[0] = false;
            spinner.setVisibility(View.GONE);
            lookupBtnRef[0].setEnabled(true);
            lookupBtnRef[0].setAlpha(1f);
            lookupBtnRef[0].setText("Look up");
            closeOrCancelRef[0].setText("Close");
        };

        Runnable runLookup = () -> {
            String query = input.getText() != null ? input.getText().toString().trim() : "";
            if (query.isEmpty()) {
                status.setTextColor(LocketUiKit.COLOR_DANGER);
                status.setText("Enter a username or user ID first.");
                return;
            }
            cancelInFlight.run();
            int seq = requestSeq.incrementAndGet();

            loading[0] = true;
            currentProfile[0] = null;
            currentAvatarUrl[0] = null;
            resultCard.setVisibility(View.GONE);
            viewAvatarBtn.setVisibility(View.GONE);
            LocketUiKit.applyButtonVariant(activity, lookupBtnRef[0], LocketUiKit.BUTTON_PRIMARY);
            lookupBtnRef[0].setEnabled(false);
            lookupBtnRef[0].setAlpha(0.55f);
            lookupBtnRef[0].setText("Looking up\u2026");
            closeOrCancelRef[0].setText("Cancel");
            spinner.setVisibility(View.VISIBLE);
            status.setTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
            status.setText("Looking up " + query + "\u2026");

            Runnable timeoutTask = () -> {
                if (seq != requestSeq.get()
                        || !LocketUiKit.isActivityAlive(activity)
                        || dialogRef[0] == null
                        || !dialogRef[0].isShowing()) {
                    return;
                }
                cancelInFlight.run();
                resetToIdle.run();
                status.setTextColor(LocketUiKit.COLOR_DANGER);
                status.setText("Lookup timed out. Check your connection and try again.");
            };
            activeTimeout[0] = timeoutTask;
            mainHandler.postDelayed(timeoutTask, LocketUsernameLookup.FRIEND_INFO_DEADLINE_MS);

            final WeakReference<Activity> activityWeak = new WeakReference<>(activity);
            final WeakReference<Dialog> dialogWeak = new WeakReference<>(dialogRef[0]);
            final WeakReference<TextView> statusWeak = new WeakReference<>(status);
            final WeakReference<ProgressBar> spinnerWeak = new WeakReference<>(spinner);
            final WeakReference<TextView> lookupBtnWeak = new WeakReference<>(lookupBtnRef[0]);
            final WeakReference<TextView> closeBtnWeak = new WeakReference<>(closeOrCancelRef[0]);
            final WeakReference<View> resultCardWeak = new WeakReference<>(resultCard);
            final WeakReference<TextView> nameWeak = new WeakReference<>(nameView);
            final WeakReference<TextView> handleWeak = new WeakReference<>(handleView);
            final WeakReference<TextView> copyHandleWeak = new WeakReference<>(copyHandleBtn);
            final WeakReference<TextView> uidWeak = new WeakReference<>(uidView);
            final WeakReference<TextView> detailsWeak = new WeakReference<>(detailsView);
            final WeakReference<View> viewAvatarWeak = new WeakReference<>(viewAvatarBtn);

            activeLookup[0] = FRIEND_INFO_EXECUTOR.submit(() -> {
                LocketUsernameLookup.FriendProfile profile = LocketUsernameLookup.lookupUserBlocking(query);
                mainHandler.post(() -> {
                    Activity a = activityWeak.get();
                    Dialog d = dialogWeak.get();
                    if (seq != requestSeq.get()
                            || a == null
                            || !LocketUiKit.isActivityAlive(a)
                            || d == null
                            || !d.isShowing()) {
                        return;
                    }
                    if (activeTimeout[0] != null) {
                        mainHandler.removeCallbacks(activeTimeout[0]);
                        activeTimeout[0] = null;
                    }
                    activeLookup[0] = null;
                    loading[0] = false;
                    ProgressBar sp = spinnerWeak.get();
                    TextView lb = lookupBtnWeak.get();
                    TextView cb = closeBtnWeak.get();
                    TextView st = statusWeak.get();
                    if (sp != null) sp.setVisibility(View.GONE);
                    if (lb != null) {
                        lb.setEnabled(true);
                        lb.setAlpha(1f);
                        lb.setText("Look up");
                    }
                    if (cb != null) cb.setText("Close");

                    if (!profile.ok) {
                        if (st != null) {
                            st.setTextColor(LocketUiKit.COLOR_DANGER);
                            st.setText(profile.error != null ? profile.error : "Couldn't look up this user.");
                        }
                        return;
                    }

                    currentProfile[0] = profile;
                    if (st != null) {
                        st.setTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
                        st.setText("Profile found.");
                    }

                    TextView nv = nameWeak.get();
                    if (nv != null) {
                        nv.setText(profile.displayName.isEmpty() ? "(No display name)" : profile.displayName);
                    }
                    TextView hv = handleWeak.get();
                    TextView chb = copyHandleWeak.get();
                    if (profile.username.isEmpty()) {
                        if (hv != null) hv.setVisibility(View.GONE);
                        if (chb != null) chb.setVisibility(View.GONE);
                    } else {
                        if (hv != null) {
                            hv.setVisibility(View.VISIBLE);
                            hv.setText("@" + profile.username);
                        }
                        if (chb != null) chb.setVisibility(View.VISIBLE);
                    }
                    TextView uv = uidWeak.get();
                    if (uv != null) uv.setText("UID: " + profile.uid);

                    StringBuilder details = new StringBuilder();
                    details.append("Locket Gold: ").append(profile.goldStatus);
                    if (!profile.friendshipStatus.isEmpty()) {
                        details.append("\nFriendship: ").append(profile.friendshipStatus);
                    }
                    if (profile.temporaryAccount != null) {
                        details.append("\nTemporary account: ").append(profile.temporaryAccount ? "Yes" : "No");
                    }
                    String safeAvatar = LocketAvatarDialog.sanitizeAvatarUrl(profile.profilePictureUrl);
                    details.append("\nProfile picture: ").append(safeAvatar != null ? "Available" : "None");
                    TextView dv = detailsWeak.get();
                    if (dv != null) dv.setText(details.toString());

                    currentAvatarUrl[0] = safeAvatar;
                    View vab = viewAvatarWeak.get();
                    if (safeAvatar != null) {
                        if (vab != null) vab.setVisibility(View.VISIBLE);
                        if (lb != null) LocketUiKit.applyButtonVariant(a, lb, LocketUiKit.BUTTON_OUTLINED);
                    } else {
                        if (vab != null) vab.setVisibility(View.GONE);
                        if (lb != null) LocketUiKit.applyButtonVariant(a, lb, LocketUiKit.BUTTON_PRIMARY);
                    }
                    View rc = resultCardWeak.get();
                    if (rc != null) rc.setVisibility(View.VISIBLE);
                });
            });
        };

        TextView closeOrCancelBtn =
                LocketUiKit.buildModalButton(activity, "Close", LocketUiKit.BUTTON_TEXT_SECONDARY, () -> {
                    if (loading[0]) {
                        cancelInFlight.run();
                        resetToIdle.run();
                        status.setTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
                        status.setText("Lookup cancelled.");
                    } else if (dialogRef[0] != null) {
                        dialogRef[0].dismiss();
                    }
                });
        closeOrCancelRef[0] = closeOrCancelBtn;

        TextView lookupBtn = LocketUiKit.buildModalButton(activity, "Look up", LocketUiKit.BUTTON_PRIMARY, runLookup);
        lookupBtnRef[0] = lookupBtn;

        input.setOnEditorActionListener((v, actionId, event) -> {
            if (isSearchAction(actionId, event)) {
                if (!loading[0]) {
                    runLookup.run();
                }
                return true;
            }
            return false;
        });

        LinearLayout actionBar = LocketUiKit.createActionBar(activity, closeOrCancelBtn, lookupBtn);
        LinearLayout.LayoutParams barLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.topMargin = LocketUiKit.dp(activity, 16);
        content.addView(actionBar, barLp);

        Dialog dialog = LocketUiKit.createDarkDialog(activity, content, true);
        dialogRef[0] = dialog;
        dialog.setOnDismissListener(ignored -> cancelInFlight.run());
        return LocketUiKit.showIfAlive(activity, dialog) ? dialog : null;
    }

    private static EditText createSearchInput(Context context, String hint) {
        EditText input = new EditText(context);
        input.setHint(hint);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
        input.setHintTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        input.setTypeface(LocketFonts.brandRegular(context));
        input.setMinimumHeight(LocketUiKit.dp(context, LocketUiKit.TOUCH_TARGET_DP));
        input.setPaddingRelative(LocketUiKit.dp(context, 14), LocketUiKit.dp(context, 12),
                LocketUiKit.dp(context, 14), LocketUiKit.dp(context, 12));
        input.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        input.setBackground(LocketUiKit.roundedRect(LocketUiKit.COLOR_CARD_ELEVATED, LocketUiKit.dp(context, 12),
                LocketUiKit.dp(context, 1), LocketUiKit.COLOR_STROKE));
        return input;
    }

    private static ProgressBar createInlineSpinner(Context context) {
        ProgressBar spinner = new ProgressBar(context);
        spinner.setIndeterminate(true);
        spinner.setIndeterminateTintList(ColorStateList.valueOf(LocketUiKit.COLOR_ACCENT));
        spinner.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        spinner.setVisibility(View.GONE);
        int size = LocketUiKit.dp(context, 20);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.setMarginEnd(LocketUiKit.dp(context, 10));
        spinner.setLayoutParams(lp);
        return spinner;
    }

    private static TextView createStatusView(Context context) {
        TextView status = new TextView(context);
        status.setText("");
        status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        status.setTextColor(LocketUiKit.COLOR_TEXT_SECONDARY);
        status.setTypeface(LocketFonts.brandRegular(context));
        status.setLineSpacing(0f, 1.25f);
        status.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        return status;
    }

    private static boolean isSearchAction(int actionId, KeyEvent event) {
        return actionId == EditorInfo.IME_ACTION_SEARCH
                || actionId == EditorInfo.IME_ACTION_DONE
                || (event != null
                        && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_UP);
    }

    private static void dismissQuietly(Dialog dialog) {
        if (dialog == null) {
            return;
        }
        try {
            if (dialog.isShowing()) {
                dialog.dismiss();
            }
        } catch (RuntimeException ignored) {
        }
    }

    private static void copyTextToClipboard(Activity activity, String label, String text, String toastMessage) {
        ClipboardManager clipboard = activity.getSystemService(ClipboardManager.class);
        if (clipboard == null) {
            Toast.makeText(activity, "Couldn't access the clipboard.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            clipboard.setPrimaryClip(ClipData.newPlainText(label, LocketUiKit.truncateForClipboard(text)));
            if (LocketUiKit.shouldShowClipboardToast()) {
                Toast.makeText(activity, toastMessage, Toast.LENGTH_SHORT).show();
            }
        } catch (RuntimeException error) {
            LocketLogger.w("LocketTools", "Failed to copy to clipboard", error);
            if (LocketUiKit.isActivityAlive(activity)) {
                Toast.makeText(activity, "Couldn't copy to clipboard.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
