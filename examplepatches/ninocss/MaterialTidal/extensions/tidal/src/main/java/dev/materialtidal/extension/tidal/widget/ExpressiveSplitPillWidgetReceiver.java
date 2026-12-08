package dev.materialtidal.extension.tidal.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import dev.materialtidal.extension.tidal.widget.ExpressiveWidgetLayoutSolver.WidgetFamily;

/**
 * Connected Material 3 Expressive Split-Pill homescreen widget provider.
 */
public final class ExpressiveSplitPillWidgetReceiver extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        ExpressiveWidgetBridge.onNativeProviderUpdate(this, context, appWidgetManager, appWidgetIds);
    }

    @Override
    public void onAppWidgetOptionsChanged(
            Context context,
            AppWidgetManager appWidgetManager,
            int appWidgetId,
            Bundle newOptions
    ) {
        ExpressiveWidgetBridge.onProviderOptionsChanged(this, context, appWidgetManager, appWidgetId, newOptions);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        ExpressiveWidgetBridge.onCustomProviderReceive(this, context, intent, WidgetFamily.SPLIT);
    }
}
