/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-13
 * Modified by lavin33, 2026-12-04
 */

package com.lavin33.rvx.runtime;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.morphe.extension.shared.runtime.RuntimeProtocol;

/** User consent and setup for the delay-only automation broadcast. */
public final class AutomationActivity extends Activity {
    private enum Operation { REFRESH, ENABLE, REVOKE, ROTATE, COPY }

    private TextView status;
    private Button toggle;
    private Button rotate;
    private Button copy;
    private boolean enabled;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!RuntimeProtocol.YOUTUBE.equals(getCallingPackage())
                || !RuntimeProtocol.trusted(this, RuntimeProtocol.YOUTUBE)) {
            finish();
            return;
        }

        setTitle("Video delay automation");
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        setContentView(createContent());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (status != null) submit(Operation.REFRESH);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        int obscured = MotionEvent.FLAG_WINDOW_IS_OBSCURED | MotionEvent.FLAG_WINDOW_IS_PARTIALLY_OBSCURED;
        return (event.getFlags() & obscured) != 0 || super.dispatchTouchEvent(event);
    }

    private ScrollView createContent() {
        ScrollView scroll = new ScrollView(this);
        GradientDrawable glass = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xf22d3549, 0xf0161925});
        glass.setCornerRadius(dp(20));
        glass.setStroke(dp(1), 0x40ffffff);
        scroll.setBackground(glass);
        scroll.setClipToOutline(true);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(20), dp(16), dp(20), dp(16));
        scroll.addView(panel);

        addText(panel, "Video delay automation", 22);
        status = addText(panel, "Checking automation status…", 16);
        addText(panel, "Only share the token with the automation app you choose. Anyone with it can change "
                + "video delay. Rotating or disabling invalidates the previous token.", 14);
        toggle = addButton(panel, "Enable automation", () -> submit(enabled ? Operation.REVOKE : Operation.ENABLE));
        copy = addButton(panel, "Copy token", () -> submit(Operation.COPY));
        rotate = addButton(panel, "Rotate token", () -> submit(Operation.ROTATE));
        toggle.setEnabled(false);
        copy.setEnabled(false);
        rotate.setEnabled(false);

        addText(panel, "Tasker / MacroDroid setup", 18);
        addText(panel, "Use a Send Intent action. Set the target to Broadcast Receiver and fill in both Package "
                + "and Class. Leave category, MIME type and data blank.", 14);
        addText(panel, "Action: " + VideoDelayReceiver.ACTION_SET_VIDEO_DELAY
                + "\nPackage: " + RuntimeProtocol.PACKAGE
                + "\nClass: " + AutomationReceiver.class.getName(), 14);
        addText(panel, "Extras:\n" + VideoDelayReceiver.EXTRA_DELAY_MS + " — signed whole milliseconds (integer "
                + "or text; " + AutomationReceiver.MIN_DELAY_MS + " to " + AutomationReceiver.MAX_DELAY_MS + "). "
                + "Negative values advance the video.\n" + AutomationReceiver.EXTRA_TOKEN
                + " — paste the copied token as text. Do not include it in shared tasks.", 14);
        addText(panel, "Tasker example: enter delay_ms:-250 and token:<paste token> in separate Extra fields. "
                + "In MacroDroid, add each extra by name and value.", 14);
        addButton(panel, "Close", this::finish);
        return scroll;
    }

    private void submit(Operation operation) {
        toggle.setEnabled(false);
        rotate.setEnabled(false);
        copy.setEnabled(false);

        Context application = getApplicationContext();
        VideoDelayReceiver.STORAGE.execute(() -> {
            AutomationCapability capability = AutomationCapability.get(application);
            boolean saved = switch (operation) {
                case ENABLE -> capability.enable();
                case REVOKE -> capability.revoke();
                case ROTATE -> capability.rotate();
                case REFRESH, COPY -> true;
            };
            boolean active = capability.enabled();
            String copiedToken = operation == Operation.COPY ? capability.tokenForCopy() : null;
            runOnUiThread(() -> showResult(operation, saved, active, copiedToken));
        });
    }

    private void showResult(Operation operation, boolean saved, boolean active, String copiedToken) {
        if (isFinishing() || isDestroyed()) return;

        enabled = active;
        status.setText(active ? "Automation enabled" : "Automation disabled");
        toggle.setText(active ? "Disable and revoke token" : "Enable automation");
        toggle.setEnabled(true);
        rotate.setEnabled(active);
        copy.setEnabled(active);

        if (!saved) {
            showMessage("Could not change the token. Try again.");
        } else if (operation == Operation.ROTATE) {
            showMessage("Token rotated. Copy the new token into your automation app.");
        } else if (copiedToken != null && hasWindowFocus()) {
            copyToken(copiedToken);
        }
    }

    private void copyToken(String token) {
        ClipData clip = ClipData.newPlainText("RVX automation token", token);
        PersistableBundle extras = new PersistableBundle();
        extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true);
        clip.getDescription().setExtras(extras);
        getSystemService(ClipboardManager.class).setPrimaryClip(clip);

        // Android 13 and later already show the system clipboard confirmation.
        if (android.os.Build.VERSION.SDK_INT < 33) showMessage("Token copied");
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private TextView addText(LinearLayout panel, String text, int size) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(Color.WHITE);
        view.setPadding(0, dp(5), 0, dp(5));
        panel.addView(view);
        return view;
    }

    private Button addButton(LinearLayout panel, String text, Runnable onClick) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setOnClickListener(view -> onClick.run());
        panel.addView(button, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        return button;
    }

    private int dp(int size) {
        return Math.round(size * getResources().getDisplayMetrics().density);
    }
}
