package app.nogoogle.gboard.voice;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.inputmethodservice.InputMethodService;
import android.util.Log;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Voice typing in another app instead of Whisper in the keyboard. The mic key hands the text field to that app's voice
 * keyboard, which types what was said and goes back to Gboard by itself. Nothing of these apps is bundled: the app has to
 * be installed and its keyboard turned on in Android's keyboard list. Gboard itself stays offline.
 */
public final class VoiceKeyboards {
    public static final String GOOGLE = "google";
    public static final String FUTO = "futo";

    private static final String STOCK_GBOARD = "com.google.android.inputmethod.latin";
    /** Google voice typing is this app's keyboard, the one stock Gboard opens when the phone is offline. */
    private static final String SPEECH_SERVICES = "com.google.android.tts";

    private VoiceKeyboards() {
    }

    /** Called on the main thread when the mic key is tapped. False when its keyboard isn't turned on: the mic uses Whisper then. */
    static boolean open(InputMethodService ime, String engine) {
        InputMethodManager imm = ime.getSystemService(InputMethodManager.class);
        InputMethodInfo keyboard = find(ime, imm.getEnabledInputMethodList(), engine);
        if (keyboard == null) return false;
        try {
            ime.switchInputMethod(keyboard.getId(), voice(imm, keyboard));
            return true;
        } catch (RuntimeException e) {
            Log.w("NoGoogleVoice", "switching to " + keyboard.getId() + " failed", e);
            return false;
        }
    }

    /** For the settings: whether the mic can open it now. */
    public static boolean available(Context c, String engine) {
        return find(c, c.getSystemService(InputMethodManager.class).getEnabledInputMethodList(), engine) != null;
    }

    /** For the settings: installed, with its keyboard turned on or off. */
    public static boolean installed(Context c, String engine) {
        return find(c, c.getSystemService(InputMethodManager.class).getInputMethodList(), engine) != null;
    }

    /** For the settings: whether its app can go online. */
    public static boolean online(Context c, String engine) {
        InputMethodInfo keyboard = find(c, c.getSystemService(InputMethodManager.class).getInputMethodList(), engine);
        return keyboard != null && c.getPackageManager().checkPermission(Manifest.permission.INTERNET, keyboard.getPackageName())
                == PackageManager.PERMISSION_GRANTED;
    }

    /** The installed voice keyboards besides Google's and FUTO's: their names by their engines. */
    public static Map<String, String> others(Context c) {
        Map<String, String> found = new LinkedHashMap<>();
        for (InputMethodInfo keyboard : c.getSystemService(InputMethodManager.class).getInputMethodList()) {
            if (keyboard.getId().equals(engine(c, keyboard))) {
                found.put(keyboard.getId(), String.valueOf(keyboard.loadLabel(c.getPackageManager())));
            }
        }
        return found;
    }

    private static InputMethodInfo find(Context c, List<InputMethodInfo> keyboards, String engine) {
        InputMethodInfo found = null;
        for (InputMethodInfo keyboard : keyboards) {
            if (!engine.equals(engine(c, keyboard))) continue;
            if (found == null || keyboard.getPackageName().equals(SPEECH_SERVICES)) found = keyboard;
        }
        return found;
    }

    /** What the setting calls this voice keyboard: GOOGLE, FUTO or its id. Null for any other keyboard. */
    private static String engine(Context c, InputMethodInfo keyboard) {
        String app = keyboard.getPackageName();
        if (app.equals(c.getPackageName()) || app.equals(STOCK_GBOARD)) return null;
        for (int i = 0; i < keyboard.getSubtypeCount(); i++) {
            if (!"voice".equals(keyboard.getSubtypeAt(i).getMode())) continue;
            return app.startsWith("com.google.android") ? GOOGLE : app.equals("org.futo.voiceinput") ? FUTO : keyboard.getId();
        }
        return null;
    }

    /** Its voice mode: the one for the phone's language if it has several. */
    private static InputMethodSubtype voice(InputMethodManager imm, InputMethodInfo keyboard) {
        for (InputMethodSubtype s : imm.getEnabledInputMethodSubtypeList(keyboard, true)) {
            if ("voice".equals(s.getMode())) return s;
        }
        return null; // Android picks
    }
}
