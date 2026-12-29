package app.morphe.extension.swiftkey.mods.settings;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import java.time.Instant;
import java.util.ArrayDeque;

public final class ModJournal {
    public enum Event {
        ENABLED, VOICE_ONNX, VOICE_GGUF, VOICE_CLOUD, VOICE_STOP, VOICE_CANCEL, VOICE_RESULT, VOICE_ERROR,
        THEME_IMPORT, THEME_EXPORT, THEME_ERROR, LAYOUT_IMPORT, LAYOUT_EXPORT, LAYOUT_ERROR,
        BACKUP_SAVED, BACKUP_RESTORED, BACKUP_ERROR, CLIPBOARD_SYNC, CLIPBOARD_ERROR
    }

    private static final int LIMIT = 200;
    private static final ArrayDeque<String> entries = new ArrayDeque<>();

    private ModJournal() {}

    public static synchronized void record(Event event) {
        if (!ModSettings.debug()) return;
        if (entries.size() == LIMIT) entries.removeFirst();
        entries.addLast(Instant.now() + "  " + event.name());
    }

    static synchronized void clear() {
        entries.clear();
    }

    static synchronized String report(Context context, String emptyMessage) {
        String version = "?";
        try {
            version = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException ignored) {
        }
        return "Device: " + oneLine(Build.MANUFACTURER) + " " + oneLine(Build.MODEL)
                + "\nAndroid: " + oneLine(Build.VERSION.RELEASE) + " (API " + Build.VERSION.SDK_INT + ")"
                + "\nFirmware: " + oneLine(Build.DISPLAY)
                + "\nSwiftKey: " + oneLine(version) + "\nMod: " + ModBuildVersion.VALUE + "\n\n"
                + (entries.isEmpty() ? emptyMessage : String.join("\n", entries)) + "\n";
    }

    private static String oneLine(String value) {
        return value == null ? "?" : value.replace('\r', ' ').replace('\n', ' ');
    }
}
