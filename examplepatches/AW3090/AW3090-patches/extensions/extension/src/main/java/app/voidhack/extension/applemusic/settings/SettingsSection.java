package app.voidhack.extension.applemusic.settings;

import android.app.Activity;
import android.view.View;
import android.widget.LinearLayout;
import app.voidhack.extension.applemusic.appearance.AppleToggle;
import app.voidhack.extension.applemusic.appearance.SettingsPage;

public final class SettingsSection {
    public final SettingsPage page;
    public final LinearLayout group;
    public final Activity activity;
    public final Runnable refresh;
    public SettingsSection(SettingsPage page, LinearLayout group, Activity activity, Runnable refresh) {
        this.page = page; this.group = group; this.activity = activity; this.refresh = refresh;
    }
    public void addEntry(String title, Runnable action) { page.addActionRow(group, title, null, action); }
    public void addEntry(String title, String summary, Runnable action) { page.addActionRow(group, title, summary, action); }
    public AppleToggle addSwitch(String title, String summary, boolean checked, java.util.function.Consumer<Boolean> onChanged) {
        separateRows();
        AppleToggle control = page.addSwitchRow(group, title, summary, checked, onChanged);
        ((View) control.getParent()).setPadding(0, page.dp(10), 0, page.dp(10));
        return control;
    }
    public void separateRows() {
        if (group.getChildCount() > 0) group.addView(page.separator(), new LinearLayout.LayoutParams(-1, 1));
    }
    public boolean isEmpty() { return group.getChildCount() == 0; }
}
