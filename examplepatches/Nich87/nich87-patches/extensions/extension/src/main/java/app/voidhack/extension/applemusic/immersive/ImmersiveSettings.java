package app.voidhack.extension.applemusic.immersive;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.util.Log;
import android.content.res.ColorStateList;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import app.voidhack.extension.applemusic.appearance.SettingsPage;
import app.voidhack.extension.applemusic.library.LibrarySettings;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public final class ImmersiveSettings {
    private static Object revision;
    private ImmersiveSettings() {}

    private static Object mutableState(Object value) { return value; }

    private static String text(Context context, String key, Object... args) {
        int id = context.getResources().getIdentifier("voidhack_immersive_" + key, "string", context.getPackageName());
        return context.getString(id, args);
    }

    public static List<?> withPreferences(List<?> items) {
        Activity activity = LibrarySettings.activity();
        if (activity == null || activity.isFinishing()) return items;
        try {
            if (revision == null) revision = mutableState(new Object());
            revision.getClass().getMethod("getValue").invoke(revision);
            ImmersivePrefs prefs = new ImmersivePrefs(activity);
            List<String> details = new ArrayList<>();
            if (prefs.enabled) {
                if (prefs.artwork) details.add(text(activity, prefs.crop ? "crop" : "blend"));
                if (prefs.bars) details.add(text(activity, "fullscreen"));
                details.add(text(activity, "hide_after", duration(activity, prefs.timeout)));
                if (prefs.awake) details.add(text(activity, "awake"));
                if (prefs.title) details.add(text(activity, "retain"));
            }
            String summary = prefs.enabled ? android.text.TextUtils.join(" · ", details) : text(activity, "off");
            return LibrarySettings.withActionCategory(items, text(activity, "category"), text(activity, "name"),
                    summary, () -> {
                        Activity owner = LibrarySettings.activity();
                        if (owner != null && !owner.isFinishing()) open(owner, () -> !owner.isFinishing() && !owner.isDestroyed(), null);
                    });
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w("ImmersivePlayer", "Could not create settings row", error);
            return items;
        }
    }

    private static String duration(Activity owner, int millis) {
        return millis == 0 ? text(owner, "off") : text(owner, "seconds", millis / 1000);
    }

    private static void changed() {
        if (revision == null) return;
        try { revision.getClass().getMethod("setValue", Object.class).invoke(revision, new Object()); }
        catch (ReflectiveOperationException error) { Log.w("ImmersivePlayer", "Could not refresh settings", error); }
    }

    static Dialog open(Activity owner, BooleanSupplier active, Runnable dismissed) {
        Page page = new Page(owner, active);
        if (dismissed != null) page.dialog.setOnDismissListener(ignored -> dismissed.run());
        return page.dialog;
    }

    private static final class Page extends SettingsPage {
        private final BooleanSupplier active;
        private final ImmersivePrefs prefs;
        private final LinearLayout body, styles, durations;
        private final String[] durationLabels = new String[ImmersivePrefs.TIMEOUTS.length];

        Page(Activity owner, BooleanSupplier active) {
            super(owner, ImmersiveSettings.text(owner, "name"), ImmersiveSettings.text(owner, "back"));
            this.active = active;
            prefs = new ImmersivePrefs(owner);
            body = createScrollBody();

            toggle(addCard(null), "enabled", "enabled", prefs.enabled);
            LinearLayout art = addCard("artwork_section");
            toggle(art, "artwork", "artwork", prefs.artwork);
            styles = new LinearLayout(owner);
            styles.setOrientation(LinearLayout.VERTICAL);
            art.addView(styles);
            showStyles(prefs.artwork, prefs.crop);

            LinearLayout display = addCard("display_section");
            toggle(display, "bars", "bars", prefs.bars);
            divide(display);
            toggle(display, "awake", "awake", prefs.awake);
            divide(display);
            toggle(display, "retain", "title", prefs.title);

            durations = addCard("timeout");
            for (int i = 0; i < durationLabels.length; i++) {
                int millis = ImmersivePrefs.TIMEOUTS[i];
                durationLabels[i] = millis == 0 ? label("off")
                        : ImmersiveSettings.text(owner, "short_seconds", millis / 1000);
            }
            showDurations(prefs.timeout);

            TextView hint = text(label("gesture_hint"), 13, false, secondary);
            hint.setPadding(dp(4), dp(12), dp(4), dp(24));
            hint.setLineSpacing(dp(3), 1f);
            body.addView(hint);
        }

        private String label(String key) { return ImmersiveSettings.text(activity, key); }

        private LinearLayout addCard(String section) {
            if (section != null) body.addView(sectionHeader(label(section)));
            LinearLayout group = card();
            body.addView(group, cardParams());
            return group;
        }

        private void divide(LinearLayout group) { group.addView(separator(), sepParams()); }

        private void toggle(LinearLayout group, String name, String key, boolean checked) {
            Switch control = addSwitchRow(group, label(name), label(name + "_description"), checked, value -> {
                if (!active.getAsBoolean()) { dialog.dismiss(); return; }
                prefs.store.edit().putBoolean(key, value).apply();
                changed();
                if (key.equals("artwork")) showStyles(value, prefs.store.getBoolean("crop", false));
            });
            control.setTrackTintList(new ColorStateList(
                    new int[][]{{android.R.attr.state_checked}, {}},
                    new int[]{(accent & 0x00FFFFFF) | 0x70000000, (systemGray & 0x00FFFFFF) | 0x50000000}));
        }

        private void showStyles(boolean enabled, boolean crop) {
            styles.removeAllViews();
            addStyle("blend", false, enabled, crop);
            addStyle("crop", true, enabled, crop);
        }

        private void addStyle(String name, boolean crop, boolean enabled, boolean selectedCrop) {
            divide(styles);
            View row = addRadioRow(styles, label(name), label(name + "_description"), selectedCrop == crop, () -> {
                if (!active.getAsBoolean()) { dialog.dismiss(); return; }
                prefs.store.edit().putBoolean("crop", crop).apply();
                changed();
                showStyles(true, crop);
            });
            row.setEnabled(enabled);
            row.setAlpha(enabled ? 1f : .5f);
        }

        private void showDurations(int selected) {
            durations.removeAllViews();
            addSegments(durations, ImmersivePrefs.TIMEOUTS, durationLabels, selected, millis -> {
                if (!active.getAsBoolean()) { dialog.dismiss(); return; }
                prefs.store.edit().putInt("timeout", millis).apply();
                changed();
                showDurations(millis);
            });
        }
    }
}
