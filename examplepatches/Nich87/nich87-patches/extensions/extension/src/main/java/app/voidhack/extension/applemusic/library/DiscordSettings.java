package app.voidhack.extension.applemusic.library;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.voidhack.extension.applemusic.discord.DiscordLine;
import app.voidhack.extension.applemusic.discord.DiscordPresence;
import app.voidhack.extension.applemusic.discord.DiscordOAuth;
import app.voidhack.extension.applemusic.discord.DiscordLoginActivity;

import java.util.ArrayList;
import java.util.List;

public final class DiscordSettings {
    private static final String ID = "application_id";
    private static final String ENABLED = "enabled";
    private static final String HIDE_PAUSED = "hide_paused";
    private static final String OAUTH = "use_oauth";
    private static final String LISTEN = "listen_button";
    private static final String PROJECT = "project_button";
    private static Object settingsRevision;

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

    // Bound to the target version's Compose mutableStateOf by the patch.
    private static Object mutableState(Object initial) { return initial; }

    public static List<?> withPreferences(List<?> items) {
        Activity activity = LibrarySettings.activity();
        if (activity == null || activity.isFinishing() || items.isEmpty()) return items;
        try {
            SharedPreferences prefs = preferences(activity);
            if (settingsRevision == null) settingsRevision = mutableState(new Object());
            MusicReflection.call(settingsRevision, "getValue");
            String id = applicationId(prefs, defaultId(activity));
            List<Object> rows = new ArrayList<>();
            rows.add(toggle(activity, prefs, ENABLED, "share", false, null));
            rows.add(toggle(activity, prefs, OAUTH, "use_oauth", false, usesOAuth(prefs) ? "OAuth 2.0" : "IPC"));
            if (usesOAuth(prefs)) {
                boolean linked = DiscordOAuth.linked(prefs, id);
                String info = DiscordOAuth.status(prefs, id);
                rows.add(action(text(activity, linked ? "unlink" : "link"),
                        statusText(activity, info), () -> {
                            if (linked) DiscordOAuth.get(activity).unlink(id);
                            else DiscordLoginActivity.open(activity);
                        }));
            }
            rows.add(action(text(activity, "id_title"), id, () -> editId(activity)));
            rows.add(toggle(activity, prefs, HIDE_PAUSED, "hide_paused", false, null));
            rows.add(action(text(activity, "display_text"), DiscordLine.NAME.read(prefs),
                    () -> DiscordTextEditor.show(activity, prefs)));
            rows.add(toggle(activity, prefs, LISTEN, "listen_toggle", true, null));
            rows.add(toggle(activity, prefs, PROJECT, "project_toggle", true, null));
            Object group = MusicReflection.create("com.apple.android.music.settings2.model.b$a",
                    "Discord Rich Presence", rows, null, 58);
            List<Object> result = new ArrayList<>(items);
            result.add(1, group);
            return result;
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w("AppleMusicDiscord", "Could not build Discord settings", error);
            return items;
        }
    }

    private static Object action(String title, String summary, Runnable click) throws ReflectiveOperationException {
        return MusicReflection.create("com.apple.android.music.settings2.model.b$b$b", title, summary,
                false, null, null, MusicReflection.action(click::run), 378);
    }

    private static Object toggle(Activity activity, SharedPreferences prefs, String key, String label,
                                 boolean initial, String summary) throws ReflectiveOperationException {
        return MusicReflection.create("com.apple.android.music.settings2.model.b$b$e",
                prefs.getBoolean(key, initial), text(activity, label), summary, true, MusicReflection.toggle(value -> {
                    prefs.edit().putBoolean(key, value).apply();
                    changed(activity);
                }));
    }

    static void changed(Activity activity) {
        DiscordPresence.refreshSharing(activity);
        invalidate();
    }

    public static void invalidate() {
        if (settingsRevision == null) return;
        try { MusicReflection.call(settingsRevision, "setValue", new Object()); }
        catch (ReflectiveOperationException error) { Log.w("AppleMusicDiscord", "Could not refresh settings", error); }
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
