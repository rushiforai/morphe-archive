package org.ungoogled.car;

import android.app.Activity;
import android.app.AlertDialog;
import android.appwidget.AppWidgetManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import org.ungoogled.ui.Vi;

/**
 * Opens Waze Mod's permission screen for Maps, from the phone (a notification sent while Android Auto runs), and
 * reconnects when the user allows it. Waze Mod's screen answers its caller, so it is started for a result.
 */
public final class WazeModAccessActivity extends Activity {
    static final String EXTRA_REQUEST = "org.ungoogled.car.WAZE_MOD_REQUEST";
    static final String UPGRADE = "background_upgrade";
    private static final int REQUEST = 1;
    private static final int REQUEST_WIDGET = 2;
    private static final String WIDGET = "vietmap_widget";
    private int widgetId = AppWidgetManager.INVALID_APPWIDGET_ID;

    /**
     * What opens Waze Mod's permission screen for Maps from the phone, or null when no Waze Mod with the Data API is
     * installed.
     */
    public static Intent request(android.content.Context context) {
        String host = WazeModSource.host(context);
        if (host == null) return null;
        if (WazeModSource.VIETMAP.equals(host)) return new Intent(context, WazeModAccessActivity.class).putExtra(WIDGET, true);
        return new Intent(context, WazeModAccessActivity.class).putExtra(EXTRA_REQUEST,
                WazeModSource.requestAccess(host));
    }

    /** Run when access was granted (the Android Auto session reconnects). */
    static volatile Runnable onGranted;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null && state.containsKey(WIDGET)) {
            widgetId = state.getInt(WIDGET);
            return;
        }
        if (getIntent().getBooleanExtra(WIDGET, false)) {
            manageWidget();
            return;
        }
        if (state != null) return;
        Intent request = getIntent().getParcelableExtra(EXTRA_REQUEST);
        if (request == null || !java.util.Objects.equals(request.getPackage(), WazeModSource.host(this))) {
            finish();
            return;
        }
        try {
            startActivityForResult(request, REQUEST);
        } catch (ActivityNotFoundException | SecurityException e) {
            Log.w("UA-WAZE", "opening Waze Mod's permission screen", e);
            finish();
        }
    }

    private void manageWidget() {
        if (!WazeModSource.VIETMAP.equals(WazeModSource.selected(this)) || !VietmapWidget.available(this)) {
            finish();
            return;
        }
        VietmapWidget widget = VietmapWidget.get(this);
        if (VietmapWidget.allowed(this)) {
            new AlertDialog.Builder(this)
                    .setTitle(Vi.t("VIETMAP LIVE widget"))
                    .setMessage(Vi.t("The VIETMAP LIVE widget is connected."))
                    .setNegativeButton(android.R.string.cancel, (dialog, which) -> finish())
                    .setPositiveButton(Vi.t("Disconnect widget"), (dialog, which) -> {
                        widget.removeBinding();
                        finish();
                    })
                    .setOnCancelListener(dialog -> finish())
                    .show();
            return;
        }
        try {
            widgetId = widget.allocateAppWidgetId();
            Bundle options = VietmapWidget.options();
            if (AppWidgetManager.getInstance(this).bindAppWidgetIdIfAllowed(widgetId, VietmapWidget.PROVIDER, options)) {
                finishWidgetBinding(true);
                return;
            }
            startActivityForResult(new Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, VietmapWidget.PROVIDER)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS, options), REQUEST_WIDGET);
        } catch (RuntimeException e) {
            Log.w("UA-VML", "Requesting widget permission", e);
            finishWidgetBinding(false);
        }
    }

    private void finishWidgetBinding(boolean allowed) {
        if (allowed && VietmapWidget.get(this).saveBinding(widgetId)) {
            widgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
            Toast.makeText(this, Vi.t("The VIETMAP LIVE widget is connected."), Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) state.putInt(WIDGET, widgetId);
    }

    @Override protected void onDestroy() {
        if (isFinishing() && widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            VietmapWidget.get(this).discard(widgetId);
        }
        super.onDestroy();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_WIDGET) {
            finishWidgetBinding(resultCode == RESULT_OK);
            return;
        }
        Log.i("UA-WAZE", "Waze Mod access: " + (resultCode == RESULT_OK ? "granted" : "refused"));
        if (requestCode == REQUEST && resultCode != RESULT_OK && getIntent().getBooleanExtra(UPGRADE, false)) {
            // Declining the upgrade leaves old read access and the manual launch button intact.
            PhoneSpeedLimit.setAutoStartWaze(this, false);
        }
        Runnable granted = onGranted;
        if (resultCode == RESULT_OK && granted != null) granted.run();
        finish();
    }
}
