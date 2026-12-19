package app.mapsvoice.extension;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;

import app.mapsvoice.extension.settings.SettingsPage;

import android.app.PendingIntent;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.os.Process;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;
import android.view.View;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The "Voice engine" row in Maps' Settings, added by the patch before "About & help". Tapping it chooses the engine,
 * tries it (Test voice) and shows what Maps' voice did (Status).
 */
@SuppressWarnings("unused")
public final class VoiceEngineSettings {

    private VoiceEngineSettings() {
    }

    // Injection points: the row's title, subtitle and click action.

    public static final String TITLE = "Voice engine";

    /** Turned on by the Navigation voice engine patch: its settings are in BYD Settings. */
    public static boolean patched() {
        return false;
    }

    public static String getSettingsSummary(Context context) {
        try {
            VoiceEngine.remember(context);
            return label(context, VoiceEngine.stored(context));
        } catch (Throwable error) {
            return "";
        }
    }

    /** The voice engine's page in BYD Settings. */
    public static void openPage(Activity host) {
        SettingsPage.open(host, null, TITLE, () -> {
            List<SettingsPage.Row> rows = new ArrayList<>();
            addRows(host, rows);
            return rows;
        });
    }

    /** Its rows, on the main page's Voice group. */
    public static void addRows(Activity host, List<SettingsPage.Row> rows) {
        rows.add(SettingsPage.Row.open("Voice engine", label(host, VoiceEngine.stored(host)), () -> showChooser(host)));
        rows.add(SettingsPage.Row.open("Test voice", "Speaks a sentence with the chosen engine", () -> testVoice(host)));
        rows.add(SettingsPage.Row.open("Voice status", "What Maps' voice uses now", () -> showStatus(host)));
    }

    private static void showChooser(Activity host) {
        String current = VoiceEngine.stored(host);
        List<String> choices = new ArrayList<>();
        choices.add(VoiceEngine.MAPS);
        choices.add(VoiceEngine.SYSTEM);
        for (String[] engine : VoiceEngine.installedEngines(host)) choices.add(engine[0]);
        // A chosen engine that was removed stays listed, so the page shows what is chosen.
        if (!choices.contains(current)) choices.add(current);
        String[] labels = new String[choices.size()];
        int checked = 0;
        for (int index = 0; index < labels.length; index++) {
            labels[index] = label(host, choices.get(index)).replace(": ", " ");
            if (choices.get(index).equals(current)) checked = index;
        }
        SettingsPage.choose(host, null, "Voice engine", labels, checked, which -> {
            String picked = choices.get(which);
            if (!picked.equals(current)) confirmRestart(host, picked);
        });
    }

    // Maps reads the choice once per process, so it restarts to use a new one.
    private static void confirmRestart(Activity host, String choice) {
        new AlertDialog.Builder(host, SettingsPage.alertTheme(host))
                .setTitle("Voice engine")
                .setMessage("Maps restarts to use " + label(host, choice) + ". Active navigation stops.")
                .setPositiveButton("Restart", (dialog, which) -> {
                    VoiceEngine.save(host, choice);
                    restart(host);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private static void restart(Activity host) {
        try {
            Intent launch = host.getPackageManager().getLaunchIntentForPackage(host.getPackageName());
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                PendingIntent pending = PendingIntent.getActivity(host, 0, launch,
                        PendingIntent.FLAG_CANCEL_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                AlarmManager alarms = (AlarmManager) host.getSystemService(Context.ALARM_SERVICE);
                if (alarms != null) alarms.set(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + 500, pending);
            }
        } catch (Throwable error) {
            Log.w(VoiceEngine.TAG, "restart scheduling failed", error);
        }
        host.finishAffinity();
        Process.killProcess(Process.myPid());
    }

    private static void showStatus(Activity host) {
        String inUse = VoiceEngine.appliedOrNull();
        String system = VoiceEngine.systemDefault(host);
        StringBuilder text = new StringBuilder()
                .append("Chosen: ").append(label(host, VoiceEngine.stored(host)))
                .append("\nIn use since Maps started: ").append(inUse == null ? "not read yet" : label(host, inUse))
                .append("\nAndroid default engine: ").append(system == null ? "none" : system)
                .append("\n\nMaps' voice uses: ")
                .append(VoiceEngine.givenEngine == null ? "not created yet (start navigation)" : VoiceEngine.givenEngine)
                .append("\nGoogle TTS names redirected: ").append(VoiceEngine.nameRedirects)
                .append("\nMaps' voice choice: ").append(VoiceEngine.mapsChoice == -1 ? "not made yet (start navigation)"
                        : VoiceEngine.mapsChoice == 0 ? "device voice only"
                        : VoiceEngine.mapsChoice == 1 ? "Google's online voice only" : "both voices")
                .append("\nGoogle's online voice skipped: ").append(VoiceEngine.deviceOnly ? "yes" : "no")
                .append("\nEngine: ").append(VoiceEngine.initResult)
                .append("\nLanguage: ").append(VoiceEngine.language)
                .append("\nPrompts asked: ").append(VoiceEngine.prompts)
                .append(VoiceEngine.refused > 0 ? " (" + VoiceEngine.refused + " refused)" : "")
                .append("\nPrompts made: ").append(VoiceEngine.done).append(", failed: ").append(VoiceEngine.failed)
                .append(VoiceEngine.failed > 0 && VoiceEngine.lastError != 0 ? " (last error " + VoiceEngine.lastError + ")" : "")
                .append("\n\nInstalled engines:");
        for (String[] engine : VoiceEngine.installedEngines(host)) {
            text.append("\n· ").append(engine[1]).append(" (").append(engine[0]).append(")");
        }
        AlertDialog.Builder status = new AlertDialog.Builder(host, SettingsPage.alertTheme(host))
                .setTitle("Voice engine status")
                .setMessage(text.toString())
                .setPositiveButton("Close", null)
                .setNeutralButton("Refresh", (dialog, which) -> showStatus(host));
        // The "Patch log" patch's log screen, when that patch is in Maps too (named, not linked, so that patch can be
        // removed on its own).
        Intent log = new Intent().setClassName(host, "app.mapsvoice.extension.patchlog.PatchLogActivity");
        if (host.getPackageManager().resolveActivity(log, 0) != null) {
            status.setNegativeButton("Patch log", (dialog, which) -> {
                try {
                    host.startActivity(log);
                } catch (Throwable error) {
                    Log.w(VoiceEngine.TAG, "Patch log screen failed", error);
                }
            });
        }
        status.show();
    }

    /** Speaks a sentence with the engine Maps' voice gets for the saved choice, and shows which engine answered. */
    private static void testVoice(Activity host) {
        String asked = VoiceEngine.packageFor(host, VoiceEngine.stored(host));
        final TextToSpeech[] holder = new TextToSpeech[1];
        try {
            holder[0] = new TextToSpeech(host.getApplicationContext(), status -> {
                TextToSpeech tts = holder[0];
                if (tts == null) return;
                if (status != TextToSpeech.SUCCESS) {
                    showResult(host, "The engine did not start (code " + status + ").");
                    tts.shutdown();
                    return;
                }
                String used = currentEngine(tts);
                tts.setLanguage(Locale.getDefault());
                tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override
                    public void onStart(String id) {
                    }

                    @Override
                    public void onDone(String id) {
                        tts.shutdown();
                    }

                    @Override
                    @SuppressWarnings("deprecation")
                    public void onError(String id) {
                        tts.shutdown();
                    }
                });
                tts.speak("In two hundred meters, turn right.", TextToSpeech.QUEUE_FLUSH, null, "maps_voice_test");
                showResult(host, "Asked for: " + asked + "\nSpeaking with: " + (used == null ? "unknown" : label(host, used)));
            }, asked);
        } catch (Throwable error) {
            showResult(host, "Test failed: " + error);
        }
    }

    private static void showResult(Activity host, String message) {
        host.runOnUiThread(() -> {
            if (host.isFinishing()) return;
            new AlertDialog.Builder(host, SettingsPage.alertTheme(host))
                    .setTitle("Test voice")
                    .setMessage(message)
                    .setPositiveButton("OK", null)
                    .show();
        });
    }

    // Helpers.

    /** The engine a TextToSpeech bound to (Android's own field; null if hidden). */
    private static String currentEngine(TextToSpeech tts) {
        try {
            Field field = TextToSpeech.class.getDeclaredField("mCurrentEngine");
            field.setAccessible(true);
            Object value = field.get(tts);
            return value instanceof String ? (String) value : null;
        } catch (Throwable error) {
            return null;
        }
    }

    private static String label(Context context, String choice) {
        if (VoiceEngine.MAPS.equals(choice)) return "Maps' default (Google TTS)";
        if (VoiceEngine.SYSTEM.equals(choice)) {
            String name = VoiceEngine.engineLabel(context, VoiceEngine.packageFor(context, choice));
            return "System default" + (name != null ? " (" + name + ")" : "");
        }
        String name = VoiceEngine.engineLabel(context, choice);
        return name != null ? name : choice + " (not installed)";
    }
}
