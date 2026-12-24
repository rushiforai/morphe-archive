package fr.josselinonduty.snapchat.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Window;

import fr.josselinonduty.snapchat.ModOverlay;

/**
 * SnapTweaks launcher entry (label "SnapTweaks", registered by the SnapTweaks Menu patch).
 * Hosts the glass control panel as a dialog in Snapchat's process; nothing is drawn over
 * Snapchat's own screens. Dismissing the current panel closes this activity.
 */
public final class SnapTweaksActivity extends Activity {
    public static final String EXTRA_TAB = "snaptweaks_tab";
    private ModPanel panel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            Window window = getWindow();
            if (window != null) window.setBackgroundDrawableResource(android.R.color.transparent);
        } catch (Throwable ignored) {
        }
        ModOverlay.ensureInit(getApplicationContext());
        showPanel(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        // Re-launch while already open: dismiss the old panel (its dismiss callback fires
        // asynchronously) and show a fresh one. The old callback compares against the current
        // panel reference, so it cannot close the activity once the replacement is in place.
        ModPanel previous = panel;
        showPanel(intent);
        if (previous != null && previous != panel) {
            try {
                previous.dismiss();
            } catch (Throwable ignored) {
            }
        }
    }

    private void showPanel(Intent intent) {
        String tab = intent == null ? null : intent.getStringExtra(EXTRA_TAB);
        try {
            final ModPanel created = new ModPanel(this, tab == null ? "home" : tab);
            created.setOnDismissListener(d -> {
                if (panel == created) {
                    panel = null;
                    if (!isFinishing() && !isDestroyed()) finish();
                }
            });
            panel = created;
            created.show();
        } catch (Throwable t) {
            finish();
        }
    }
}
