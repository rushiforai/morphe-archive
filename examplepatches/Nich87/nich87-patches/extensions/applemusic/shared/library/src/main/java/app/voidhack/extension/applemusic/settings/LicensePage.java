package app.voidhack.extension.applemusic.settings;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import app.voidhack.extension.applemusic.appearance.SettingsPage;

import java.io.IOException;
import java.util.List;

import static app.voidhack.extension.applemusic.settings.PatchSettings.backLabel;
import static app.voidhack.extension.applemusic.settings.PatchSettings.label;
import app.voidhack.extension.applemusic.diagnostics.PatchLog;

final class LicensePage extends SettingsPage {
    static void open(Activity activity, List<LicenseDocument> documents) {
        SettingsPage page = new SettingsPage(activity, label(activity, "licenses"), backLabel(activity));
        LinearLayout body = page.createScrollBody();
        LinearLayout group = null;
        String component = null;
        for (LicenseDocument document : documents) {
            if (!document.component.equals(component)) {
                component = document.component;
                body.addView(page.sectionHeader(component));
                group = page.addListGroup(body);
            }
            page.addActionRow(group, label(activity, document.titleKey), null, () -> new LicensePage(activity, document));
        }
    }

    private LicensePage(Activity activity, LicenseDocument document) {
        super(activity, document.component, backLabel(activity));
        new Thread(() -> {
            try {
                List<String> blocks = LicenseDocument.readBlocks(activity.getAssets().open(document.asset));
                activity.runOnUiThread(() -> {
                    if (dialog.isShowing()) showDocument(blocks);
                });
            } catch (IOException error) {
                PatchLog.w("Nich87 Patches", "Could not read " + document.asset, error);
                activity.runOnUiThread(() -> {
                    if (dialog.isShowing()) createScrollBody().addView(text(label(activity, "license_error"), 16, false, secondary));
                });
            }
        }, "Nich87 licenses").start();
    }

    private void showDocument(List<String> blocks) {
        ListView list = new ListView(activity);
        list.setDivider(null);
        list.setPadding(dp(20), dp(16), dp(20), dp(24));
        list.setClipToPadding(false);
        list.setAdapter(new BaseAdapter() {
            @Override public int getCount() { return blocks.size(); }
            @Override public String getItem(int position) { return blocks.get(position); }
            @Override public long getItemId(int position) { return position; }
            @Override public boolean areAllItemsEnabled() { return false; }
            @Override public boolean isEnabled(int position) { return false; }

            @Override public View getView(int position, View recycled, ViewGroup parent) {
                TextView row = (TextView) recycled;
                if (row == null) {
                    row = text("", 15, false, primary);
                    row.setLayerType(View.LAYER_TYPE_NONE, null);
                    row.setTextIsSelectable(true);
                }
                row.setText(getItem(position));
                return row;
            }
        });
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
    }
}
