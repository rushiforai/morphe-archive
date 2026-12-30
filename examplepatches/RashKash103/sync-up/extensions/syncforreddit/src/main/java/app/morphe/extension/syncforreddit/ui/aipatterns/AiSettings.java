package app.morphe.extension.syncforreddit.ui.aipatterns;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.widget.EditText;
import android.widget.FrameLayout;

import androidx.preference.Preference;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.PrivateSettings;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen;

/**
 * The AI check's rows under Settings > Media: when to check on the phone, which online service
 * to ask and when, and the service's key. Wired as Sync's screen finishes loading its rows.
 *
 * @noinspection unused
 */
public final class AiSettings {

    /** Which online service is asked: NONE, {@link OnlineCheck#OPENAI}, or GOOGLE. */
    static final String ONLINE = "sync_up_ai_online";
    static final String NONE = "none";

    /** When it is asked: {@link AiPatterns#ASKED} or {@link AiPatterns#EVERY}. */
    static final String ONLINE_WHEN = "sync_up_ai_online_when";

    /** The rows of the screen last loaded, for the warning and for following a change. */
    private static WeakReference<Preference> anyRow = new WeakReference<>(null);
    private static WeakReference<pa.d> lastScreen = new WeakReference<>(null);
    private static boolean listening;

    private AiSettings() {}

    public static boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    /** The service chosen, or NONE. */
    static String service() {
        String chosen = SyncUpSettings.word(ONLINE, NONE);
        return OnlineCheck.OPENAI.equals(chosen) || OnlineCheck.GOOGLE.equals(chosen)
                ? chosen : NONE;
    }

    /** Whether the service is asked about every picture by itself. */
    static boolean onlineByItself() {
        return !NONE.equals(service())
                && AiPatterns.EVERY.equals(SyncUpSettings.word(ONLINE_WHEN, AiPatterns.ASKED));
    }

    /** Called as any of Sync's settings screens finishes loading its rows. */
    public static void settle(pa.d screen) {
        if (screen == null || !isPatchIncluded()) return;
        try {
            Preference service = screen.y(ONLINE);
            if (service == null) return;
            lastScreen = new WeakReference<>(screen);
            anyRow = new WeakReference<>(service);
            typedInto(screen.y(OnlineCheck.OPENAI_KEY), OnlineCheck.OPENAI_KEY,
                    "OpenAI API key", "Paste the key", false);
            typedInto(screen.y(OnlineCheck.GOOGLE_ACCOUNT), OnlineCheck.GOOGLE_ACCOUNT,
                    "Google service account", "Paste the service account's JSON key", true);
            showWhatApplies(screen);
            listen();
        } catch (Exception ex) {
            Logger.printInfo(() -> "ai patterns: could not wire the settings: " + ex);
        }
    }

    /** Only the rows for the service chosen are shown. */
    private static void showWhatApplies(pa.d screen) {
        String chosen = service();
        Preference when = screen.y(ONLINE_WHEN);
        Preference openai = screen.y(OnlineCheck.OPENAI_KEY);
        Preference google = screen.y(OnlineCheck.GOOGLE_ACCOUNT);
        if (when != null) when.H0(!NONE.equals(chosen));
        if (openai != null) openai.H0(OnlineCheck.OPENAI.equals(chosen));
        if (google != null) google.H0(OnlineCheck.GOOGLE.equals(chosen));
    }

    private static void listen() {
        if (listening) return;
        listening = true;
        SyncUpSettings.whenChanged("sync_up_ai_online", () -> {
            pa.d screen = lastScreen.get();
            if (screen != null) showWhatApplies(screen);
            if (onlineByItself()) warn();
        });
    }

    /** Checking online by itself uploads every picture opened, which the reader pays for. */
    private static void warn() {
        Preference row = anyRow.get();
        if (row == null) return;
        Context context = row.k();
        String who = OnlineCheck.named(service());
        OnScreen.show(new AlertDialog.Builder(context)
                .setTitle("Check every picture with " + who + "?")
                .setMessage("Every picture you open will be uploaded to " + who + ". Each check "
                        + "uses your " + who + " account’s quota and may be billed to it.")
                .setPositiveButton("Check every picture", null)
                .setNegativeButton("Only when I ask", (dialog, which) -> {
                    SharedPreferences settings = SyncUpSettings.store();
                    if (settings != null) {
                        settings.edit().putString(ONLINE_WHEN, AiPatterns.ASKED).apply();
                    }
                }));
    }

    /** A row whose value is typed or pasted in, kept in a file of our own. */
    private static void typedInto(Preference row, String key, String title, String hint,
                                  boolean overLines) {
        if (row == null) return;
        say(row, key);
        row.A0(tapped -> {
            ask(tapped, key, title, hint, overLines);
            return true;
        });
    }

    private static void say(Preference row, String key) {
        row.D0(PrivateSettings.text(row.k(), key).trim().isEmpty() ? "Not set" : "Set");
    }

    private static void ask(Preference row, String key, String title, String hint,
                            boolean overLines) {
        Context context = row.k();
        // A field holding a secret is not put on a screen that is being recorded.
        if (OnScreen.refuseEditing(context)) return;
        EditText typing = new EditText(context);
        typing.setText(PrivateSettings.text(context, key));
        typing.setSelection(typing.getText().length());
        typing.setHint(hint);
        if (overLines) {
            typing.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            typing.setMinLines(3);
            typing.setMaxLines(8);
        } else {
            typing.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            typing.setSingleLine(true);
        }
        FrameLayout around = new FrameLayout(context);
        int edge = Math.round(20 * context.getResources().getDisplayMetrics().density);
        around.setPadding(edge, edge / 2, edge, 0);
        around.addView(typing);
        OnScreen.show(new AlertDialog.Builder(context)
                .setTitle(title)
                .setView(around)
                .setPositiveButton("Save", (dialog, which) -> {
                    // Into a file of our own, never Sync's: Sync's is what a backup carries.
                    PrivateSettings.put(context, key, typing.getText().toString().trim());
                    say(row, key);
                })
                .setNegativeButton("Cancel", null));
    }
}
