package dev.syrup.tekelsilen.extension;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import app.reseam.runtime.Export;
import app.reseam.runtime.Reseam;
import app.reseam.runtime.ui.BrandDialog;

import com.vodafone.selfservis.core.model.general.DetailedPackageInfo;

import dev.syrup.tekelsilen.vodafone.settings.VodafoneStrings;

import java.util.ArrayList;
import java.util.List;

/**
 * Asks which usage a small widget shows, so that several of them can show different ones. Android opens it for the
 * widget. Without a choice, a widget shows the first usage that the settings choose.
 */
@Export
public final class WidgetChoice extends Activity {
    private static final String PREFERENCES = "tekel_silen_widgets";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        int widget = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
        if (widget == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish();
            return;
        }
        // The widget is also added when nothing is chosen. It shows the first usage then.
        setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widget));

        List<String> ids = new ArrayList<>();
        List<String> names = new ArrayList<>();
        ids.add(null);
        names.add(VodafoneStrings.INSTANCE.getWidgetChoiceFirst());
        for (DetailedPackageInfo info : UsageWidget.all(this)) {
            String name = UsageWidget.name(info);
            ids.add(id(info));
            names.add(names.contains(name) ? name + " - " + info.getDescription() : name);
        }
        BrandDialog.Builder dialog = Reseam.bundle(SettingsSection.BUNDLE).ui(this).dialog();
        dialog.title(VodafoneStrings.INSTANCE.getWidgetChoice())
                .choices(names.toArray(new String[0]), Math.max(0, ids.indexOf(chosen(this, widget))),
                        index -> choose(widget, ids.get(index)))
                .dismissAction(getString(android.R.string.cancel))
                .onDismiss(this::finish)
                .show();
    }

    private void choose(int widget, String id) {
        preferences(this).edit().putString(String.valueOf(widget), id).apply();
        UsageWidget.draw(getApplicationContext(), AppWidgetManager.getInstance(this), widget);
    }

    /** The usage that a small widget shows, or null if there is none or the chosen one is gone. */
    static DetailedPackageInfo usage(Context context, int widget) {
        String chosen = chosen(context, widget);
        if (chosen == null) {
            List<DetailedPackageInfo> items = UsageWidget.items(context);
            return items.isEmpty() ? null : items.get(0);
        }
        for (DetailedPackageInfo info : UsageWidget.all(context)) if (chosen.equals(id(info))) return info;
        return null;
    }

    /** Called when a widget is removed. */
    static void forget(Context context, int widget) {
        preferences(context).edit().remove(String.valueOf(widget)).apply();
    }

    /** The id of a usage. That of the tariff leaves out the product, so that it stays the same with a new tariff. */
    private static String id(DetailedPackageInfo info) {
        String product = UsageWidget.isTariff(info) ? DetailedPackageInfo.PACKAGE_TYPE_PACKAGE : AddOnSettings.id(info);
        return product + ":" + info.getTrafficType() + ":" + info.getTrafficDirectionCode();
    }

    private static String chosen(Context context, int widget) {
        return preferences(context).getString(String.valueOf(widget), null);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }
}
