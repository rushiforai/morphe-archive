/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-13.
 */

package app.morphe.extension.shared.settings.preference;

import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.shared.utils.Utils.dipToPixels;
import static app.morphe.extension.shared.utils.Utils.showToastShort;

import android.app.Activity;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.morphe.extension.shared.runtime.RuntimeClient;
import app.morphe.extension.shared.runtime.RuntimeProtocol;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.SheetBottomDialog;
import app.morphe.extension.shared.utils.BaseThemeUtils;

final class RuntimeStatusDialog {
    static final String PREFERENCE_KEY = "rvx_runtime_status";

    private static final String MODULE_URL = "https://github.com/lavinhoque33/revanced-patches/tree/runtime";
    private static final String AUTOMATION_ACTIVITY = RuntimeProtocol.PACKAGE + ".AutomationActivity";
    private static final int AUTOMATION_REQUEST_CODE = 46;
    private static final int STATUS_INTERVAL_MS = 500;

    private final Activity activity;
    private final boolean youtube;
    private final Dialog dialog;
    private final TextView message;
    private final Button automation;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Runnable updateStatus = this::updateStatus;
    private RuntimeClient.Status displayedStatus;

    static Dialog show(Activity activity) {
        RuntimeStatusDialog statusDialog = new RuntimeStatusDialog(activity);
        RuntimeClient.refresh(activity);
        statusDialog.dialog.show();
        statusDialog.updateStatus();
        return statusDialog.dialog;
    }

    private RuntimeStatusDialog(Activity activity) {
        this.activity = activity;
        youtube = RuntimeProtocol.YOUTUBE.equals(activity.getPackageName());

        int foreground = BaseThemeUtils.getAppForegroundColor();
        LinearLayout panel = SheetBottomDialog.createMainLayout(activity, null);
        panel.addView(SheetBottomDialog.createTitle(activity, str("rvx_runtime_status_title"), foreground));

        ScrollView scroll = SheetBottomDialog.createCappedScrollView(activity);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int inset = dipToPixels(16);
        content.setPadding(inset, 0, inset, inset);
        scroll.addView(content);
        panel.addView(scroll);

        message = new TextView(activity);
        message.setId(android.R.id.message);
        message.setTextColor(foreground);
        message.setTextSize(16);
        message.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        content.addView(message);

        dialog = SheetBottomDialog.createSlideDialog(activity, panel, 200);
        dialog.setOnDismissListener(ignored -> mainHandler.removeCallbacks(updateStatus));
        automation = youtube ? addButton(content, android.R.id.button3,
                str("rvx_runtime_automation"), this::openAutomation, false) : null;
        addButton(content, android.R.id.button2, str("rvx_runtime_module"), this::openModule, false);
        addButton(content, android.R.id.button1, activity.getString(android.R.string.ok), dialog::dismiss, true);
    }

    private Button addButton(LinearLayout content, int id, String title, Runnable action, boolean primary) {
        Button button = CustomDialog.createButton(activity, dialog, title, action, primary, false);
        button.setId(id);
        button.setSingleLine(false);
        button.setEllipsize(null);
        button.setMinHeight(dipToPixels(48));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dipToPixels(8);
        content.addView(button, params);
        return button;
    }

    private void updateStatus() {
        if (!dialog.isShowing()) return;

        RuntimeClient.Status status = RuntimeClient.status();
        if (status != displayedStatus) {
            displayedStatus = status;
            renderStatus(status);
        }
        mainHandler.postDelayed(updateStatus, STATUS_INTERVAL_MS);
    }

    private void renderStatus(RuntimeClient.Status status) {
        String version = status.version.isEmpty() ? str("rvx_runtime_version_unknown") : status.version;
        StringBuilder text = new StringBuilder(str("rvx_runtime_version", version)).append('\n')
                .append(str("rvx_runtime_connection", str("rvx_runtime_state_" + status.state)));
        if (youtube) {
            addCapability(text, "rvx_runtime_video_delay", status.videoDelay);
            addCapability(text, "rvx_runtime_ghost", status.ghost);
            addCapability(text, "rvx_runtime_music_target", status.discovery);
        } else {
            addCapability(text, "rvx_runtime_jam", status.jam);
            addCapability(text, "rvx_runtime_discord", status.discord);
        }
        addCapability(text, "rvx_runtime_local_provider", status.localProvider);
        boolean complete = status.localProvider && (youtube
                ? status.videoDelay && status.ghost && status.discovery : status.jam && status.discord);
        String guidance = guidanceKey(status.state, complete);
        if (guidance != null) text.append("\n\n").append(str(guidance));
        message.setText(text);

        if (automation != null) {
            automation.setVisibility(status.videoDelay && isAutomationAllowed(activity, status.state)
                    ? View.VISIBLE : View.GONE);
        }
    }

    private static void addCapability(StringBuilder text, String key, boolean available) {
        String state = str(available ? "rvx_runtime_capability_available" : "rvx_runtime_capability_unavailable");
        text.append('\n').append(str("rvx_runtime_capability", str(key), state));
    }

    static String guidanceKey(String state, boolean available) {
        return switch (state) {
            case "missing" -> "rvx_runtime_install_guidance";
            case "untrusted" -> "rvx_runtime_untrusted_guidance";
            case "incompatible" -> "rvx_runtime_update_guidance";
            case "disconnected" -> "rvx_runtime_reconnect_guidance";
            case "connected" -> available ? null : "rvx_runtime_capability_guidance";
            default -> null;
        };
    }

    static boolean isAutomationAllowed(Context context, String state) {
        return "connected".equals(state)
                && RuntimeProtocol.YOUTUBE.equals(context.getPackageName())
                && RuntimeProtocol.trusted(context, RuntimeProtocol.PACKAGE);
    }

    private void openAutomation() {
        // Recheck the current session and signer; the displayed snapshot may already be stale.
        RuntimeClient.Status status = RuntimeClient.status();
        if (status.videoDelay && isAutomationAllowed(activity, status.state)) {
            try {
                Intent intent = new Intent().setClassName(RuntimeProtocol.PACKAGE, AUTOMATION_ACTIVITY);
                activity.startActivityForResult(intent, AUTOMATION_REQUEST_CODE);
                dialog.dismiss();
                return;
            } catch (ActivityNotFoundException | SecurityException ignored) {
                // The installed module may have been replaced or may predate the configuration activity.
            }
        }
        showToastShort(str("rvx_runtime_automation_unavailable"));
    }

    private void openModule() {
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(MODULE_URL)));
            dialog.dismiss();
        } catch (ActivityNotFoundException ignored) {
            showToastShort(str("rvx_runtime_browser_unavailable"));
        }
    }
}
