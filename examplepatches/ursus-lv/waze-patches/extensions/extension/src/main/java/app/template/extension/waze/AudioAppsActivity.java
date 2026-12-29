package app.template.extension.waze;

import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Chooses the apps for Waze's audio player. Opened from there and from "Ursus patch settings". */
public final class AudioAppsActivity extends PatchPageActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        header("Audio Apps", "Choose the apps to show in Waze's audio player. An app can still refuse "
                + "to be controlled by Waze.");
        // Loads the icons, so not on the main thread.
        ThemePacks.EXECUTOR.execute(() -> {
            List<AudioApps.App> apps = new ArrayList<>();
            try {
                for (AudioApps.App app : AudioApps.installed()) apps.add(app);
            } catch (Throwable t) {
                Log.e("AudioApps", "Could not list the apps", t);
            }
            runOnUiThread(() -> {
                if (!isDestroyed()) show(apps);
            });
        });
    }

    private void show(List<AudioApps.App> apps) {
        LinearLayout card = card();
        if (apps.isEmpty()) {
            card.addView(label("No audio apps found", 18, textColor, true));
            TextView hint = label("Only apps that also work with Android Auto can be controlled.",
                    14, faintColor, false);
            hint.setPadding(0, dp(4), 0, 0);
            card.addView(hint);
            return;
        }
        for (AudioApps.App app : apps) card.addView(row(app));
    }

    private LinearLayout row(AudioApps.App app) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(64));
        ImageView icon = new ImageView(this);
        icon.setImageDrawable(app.icon);
        row.addView(icon, new LinearLayout.LayoutParams(dp(40), dp(40)));

        LinearLayout text = new LinearLayout(this);
        text.setOrientation(LinearLayout.VERTICAL);
        text.setPadding(dp(16), dp(8), dp(12), dp(8));
        text.addView(label(app.name, 16, textColor, false));
        if (app.isShownByWaze) {
            text.addView(label("Waze supports this app itself", 14, faintColor, false));
        }
        row.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (app.isShownByWaze) return row;

        Switch picked = new Switch(this);
        picked.setChecked(app.isPicked);
        picked.setContentDescription(app.name);
        picked.setOnCheckedChangeListener((view, isPicked) -> AudioApps.pick(app.id, isPicked));
        row.addView(picked);
        row.setOnClickListener(view -> picked.toggle());
        return row;
    }
}
