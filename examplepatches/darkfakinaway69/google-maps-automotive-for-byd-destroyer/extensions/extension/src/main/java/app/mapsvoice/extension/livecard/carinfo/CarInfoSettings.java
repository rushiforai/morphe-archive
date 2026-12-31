package app.mapsvoice.extension.livecard.carinfo;

import static app.mapsvoice.words.Words.t;

import android.app.Activity;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.Toast;

import app.mapsvoice.extension.settings.SettingsPage;

/** BYD Settings → Live cards → Car info: a panel drawn with Compose (see {@link CardModule}), like the card. */
public final class CarInfoSettings {
    private static boolean open;

    private CarInfoSettings() {
    }

    /** Opens the page over [host]; [regular] and [medium] are Maps' font. Main thread. */
    public static void open(Activity host, SharedPreferences preferences, Typeface regular, Typeface medium) {
        if (open) return;
        open = true;
        CarInfoCard.worker.execute(() -> {
            CardModule loaded = null;
            try {
                loaded = CardModule.load(host);
            } catch (Throwable error) {
                Log.e(CarInfo.TAG, "could not load the settings", error);
            }
            final CardModule module = loaded;
            final Bundle info = CarInfo.info(host);
            host.runOnUiThread(() -> {
                try {
                    if (module == null) throw new IllegalStateException("no module");
                    if (host.isFinishing() || host.isDestroyed()) open = false;
                    else show(host, preferences, module, info, regular, medium);
                } catch (Throwable error) {
                    open = false;
                    Log.e(CarInfo.TAG, "could not show the settings", error);
                    Toast.makeText(host, t("Couldn't show these settings"), Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private static void show(Activity host, SharedPreferences preferences, CardModule module, Bundle info,
                             Typeface regular, Typeface medium) throws Exception {
        final Dialog dialog = new Dialog(host, SettingsPage.dialogTheme(host));
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        final boolean dark = SettingsPage.systemDark(host);
        final View[] page = new View[1];
        final Runnable update = () -> {
            Bundle values = new Bundle();
            values.putBoolean("dark", dark);
            values.putString("theme", CarInfo.theme);
            if (Destroyer05.is(info)) values.putBundle("destroyer05", Destroyer05.page(preferences, info));
            try {
                module.update(page[0], values);
            } catch (Throwable error) {
                Log.w(CarInfo.TAG, "could not update the settings", error);
            }
        };
        page[0] = module.createCarSettings(host, action -> {
            if ("close".equals(action)) {
                dialog.dismiss();
                return;
            }
            Destroyer05.change(preferences, action);
            update.run();
        });
        module.setFont(page[0], regular, medium);
        update.run();

        DisplayMetrics metrics = host.getResources().getDisplayMetrics();
        FrameLayout panel = new FrameLayout(host);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(CarInfoCard.color(dark));
        shape.setCornerRadius(28 * metrics.density);
        panel.setBackground(shape);
        panel.setClipToOutline(true);
        panel.addView(page[0]);
        dialog.setContentView(panel);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(Math.min(Math.round(metrics.widthPixels * 0.9f), Math.round(880 * metrics.density)),
                    WindowManager.LayoutParams.WRAP_CONTENT);
        }
        dialog.setOnDismissListener(d -> open = false);
        dialog.show();
    }
}
