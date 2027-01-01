package app.voidhack.extension.applemusic.discord;

import app.voidhack.extension.applemusic.shared.LibraryStrings;
import app.voidhack.extension.applemusic.shared.LibraryUi;
import app.voidhack.extension.applemusic.settings.PatchSettings;
import app.voidhack.extension.applemusic.settings.SettingsSection;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.voidhack.extension.applemusic.appearance.SettingsPage;

import java.lang.ref.WeakReference;

public final class DiscordSettings {
    private static final String ID = "application_id";
    private static final String ENABLED = "enabled";
    private static final String HIDE_PAUSED = "hide_paused";
    private static final String OAUTH = "use_oauth";
    private static final String LISTEN = "listen_button";
    private static final String PROJECT = "project_button";
    private static WeakReference<Page> currentPage = new WeakReference<>(null);

    private DiscordSettings() {}

    public static String text(Context context, String key) {
        return context.getString(context.getResources().getIdentifier(
                "voidhack_discord_" + key, "string", context.getPackageName()));
    }

    private static String statusText(Context context, String status) {
        if (status == null) return null;
        int separator = status.indexOf(':');
        if (separator < 0) return text(context, status);
        return text(context, status.substring(0, separator)) + " (" + status.substring(separator + 1) + ")";
    }

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("voidhack_discord_presence", Context.MODE_PRIVATE);
    }

    public static boolean sharing(SharedPreferences prefs) { return prefs.getBoolean(ENABLED, false); }
    public static boolean hidePaused(SharedPreferences prefs) { return prefs.getBoolean(HIDE_PAUSED, false); }
    public static boolean usesOAuth(SharedPreferences prefs) { return prefs.getBoolean(OAUTH, false); }
    public static boolean projectButton(SharedPreferences prefs) { return prefs.getBoolean(PROJECT, true); }
    public static String listenButton(Context context, SharedPreferences prefs) {
        return prefs.getBoolean(LISTEN, true) ? text(context, "listen") : null;
    }

    public static String applicationId(SharedPreferences prefs, String defaultId) {
        return prefs.getString(ID, defaultId);
    }

    public static String defaultId(Context context) { return text(context, "application_id"); }

    public static void open(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        currentPage = new WeakReference<>(new Page(activity));
    }

    public static void contributeSettings(SettingsSection section) {
        section.addEntry("Discord Rich Presence", () -> open(section.activity));
    }

    private static final class Page extends SettingsPage {
        private final SharedPreferences prefs;
        private final LinearLayout body = createScrollBody();

        Page(Activity activity) {
            super(activity, "Discord Rich Presence", PatchSettings.backLabel(activity));
            prefs = preferences(activity);
            refresh();
        }

        private void refresh() {
            body.removeAllViews();
            String id = applicationId(prefs, defaultId(activity));
            boolean oauth = usesOAuth(prefs);
            LinearLayout connection = addListGroup(body);
            toggle(connection, ENABLED, "share", false, null);
            toggle(connection, OAUTH, "use_oauth", false, oauth ? "OAuth 2.0" : "IPC");
            if (oauth) {
                boolean linked = DiscordOAuth.linked(prefs, id);
                addActionRow(connection, DiscordSettings.text(activity, linked ? "unlink" : "link"),
                        statusText(activity, DiscordOAuth.status(prefs, id)), () -> {
                            if (linked) DiscordOAuth.get(activity).unlink(id);
                            else DiscordLoginActivity.open(activity);
                        });
            }
            addActionRow(connection, DiscordSettings.text(activity, "id_title"), id, () -> editId(activity));

            LinearLayout display = addListGroup(body);
            toggle(display, HIDE_PAUSED, "hide_paused", false, null);
            addActionRow(display, DiscordSettings.text(activity, "display_text"), DiscordLine.NAME.read(prefs),
                    () -> DiscordTextEditor.show(activity, prefs));

            LinearLayout buttons = addListGroup(body);
            toggle(buttons, LISTEN, "listen_toggle", true, null);
            toggle(buttons, PROJECT, "project_toggle", true, null);
        }

        private void toggle(LinearLayout group, String key, String label, boolean initial, String summary) {
            separateRows(group);
            addSwitchRow(group, DiscordSettings.text(activity, label), summary, prefs.getBoolean(key, initial), value -> {
                prefs.edit().putBoolean(key, value).apply();
                DiscordPresence.refreshSharing(activity);
                if (OAUTH.equals(key)) refresh();
            }).setMinHeight(dp(52));
        }
    }

    static void changed(Activity activity) {
        DiscordPresence.refreshSharing(activity);
        invalidate();
    }

    public static void invalidate() {
        Page page = currentPage.get();
        if (page == null || !page.dialog.isShowing() || page.activity.isFinishing() || page.activity.isDestroyed()) return;
        page.refresh();
    }

    private static boolean valid(String value) {
        if (value.isEmpty()) return true;
        if (!value.matches("[1-9][0-9]{0,19}")) return false;
        try { Long.parseUnsignedLong(value); return true; }
        catch (NumberFormatException error) { return false; }
    }

    private static void editId(Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        SharedPreferences prefs = preferences(activity);
        String initial = defaultId(activity);
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        int inset = Math.round(24 * activity.getResources().getDisplayMetrics().density);
        body.setPadding(inset, inset / 2, inset, 0);
        EditText field = new EditText(activity);
        field.setId(View.generateViewId());
        field.setSingleLine();
        field.setInputType(InputType.TYPE_CLASS_NUMBER);
        field.setSelectAllOnFocus(true);
        field.setHint(initial);
        field.setText(prefs.getString(ID, ""));
        body.addView(field);
        TextView hint = new TextView(activity);
        hint.setText(text(activity, "id_hint"));
        body.addView(hint);
        Dialog dialog = new LibraryUi(activity, text(activity, "id_title")).view(body)
                .negative(activity.getString(android.R.string.cancel), null)
                .positive(activity.getString(LibraryStrings.id(activity, "string", "done")), (d, which) -> {
                    String value = field.getText().toString();
                    if (!valid(value)) return;
                    SharedPreferences.Editor editor = prefs.edit();
                    if (value.isEmpty() || value.equals(initial)) editor.remove(ID);
                    else editor.putString(ID, value);
                    editor.apply();
                    changed(activity);
                }).show();
        View save = dialog.findViewById(android.R.id.button1);
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                boolean accepted = valid(s.toString());
                save.setEnabled(accepted);
                field.setError(accepted ? null : text(activity, "invalid_id"));
            }
            @Override public void afterTextChanged(Editable value) {}
        });
    }
}
