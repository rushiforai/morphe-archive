package org.ungoogled.waze;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.LruCache;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Switch;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Runtime overrides for the Waze system voice patch. */
public final class WazeVoicePrompts {
    private static final String ENABLED = "system-voice-enabled";
    private static final String SYSTEM_MODE = "system-tts:";
    private static final String OBSERVED = "used-prompt:";
    private static volatile SharedPreferences preferences;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<String, String> texts = new LruCache<>(512);
    private static final LruCache<String, WazePromptCatalog.Prompt> recordings = new LruCache<>(256);
    private static final Map<String, String> recentRecordings = new ConcurrentHashMap<>();
    private static Context app;
    private static WazePromptCatalog catalog;

    private WazeVoicePrompts() {}

    public static void init(Context context) {
        WazePromptCatalog loaded = new WazePromptCatalog();
        try (InputStreamReader reader = new InputStreamReader(
                context.getAssets().open("res/key_value_tts_strings.txt"), StandardCharsets.UTF_8)) {
            loaded.loadAppText(reader);
        } catch (IOException error) {
            Log.w("WazeVoicePrompts", "Could not read Waze's announcement labels", error);
        }
        try {
            String root = "res/sound/";
            for (String folder : new String[]{root + "common", root + "eng"}) {
                loaded.loadSounds(folder, context.getAssets().list(folder));
            }
            String[] folders = context.getAssets().list("res/sound");
            if (folders != null) {
                for (String folder : folders) {
                    if (folder.equals("common") || folder.equals("eng")) continue;
                    loaded.loadSounds(root + folder, context.getAssets().list(root + folder));
                }
            }
        } catch (IOException error) {
            Log.w("WazeVoicePrompts", "Could not list Waze's bundled sound files", error);
        }
        app = context.getApplicationContext();
        catalog = loaded;
        SharedPreferences prefs = app.getSharedPreferences("waze_system_voice_prompts", Context.MODE_PRIVATE);
        migrateStartDrive(prefs, loaded.forRecording(null, "startdrive"));
        preferences = prefs;
        if (isEnabled()) WazePlayback.init(app);
        WazePromptAudio.prune(app, preferences);
    }

    // Previously all ten recordings shared one preference and one audio file.
    private static void migrateStartDrive(SharedPreferences prefs, WazePromptCatalog.Prompt original) {
        if (prefs.getBoolean("split-start-drive", false)) return;
        SharedPreferences.Editor edit = prefs.edit();
        String phrase = customPhrase(prefs, original);
        List<WazePromptAudio> audio = WazePromptAudio.load(app, prefs, original.id);
        for (int i = 1; i <= 9; i++) {
            String id = "startdrive" + i;
            if (!audio.isEmpty()) WazePromptAudio.save(prefs, edit, id, audio);
            else if (!phrase.isEmpty()) edit.putString(id, phrase);
            if (prefs.getBoolean(SYSTEM_MODE + original.id, false)) edit.putBoolean(SYSTEM_MODE + id, true);
        }
        edit.putBoolean("split-start-drive", true).apply();
    }

    static boolean isEnabled() {
        SharedPreferences prefs = preferences;
        return prefs != null && prefs.getBoolean(ENABLED, false);
    }

    public static void rememberText(String key, String text) {
        if (key != null && !key.isEmpty() && text != null && !text.trim().isEmpty()) texts.put(key, text);
    }

    // Waze plays downloaded free text later using opaque cache spans. Only retain known
    // catalogue IDs across launches; never store free text, road names, URLs or file paths.
    public static void rememberDownload(String key, String text) {
        rememberText(key, text);
        SharedPreferences prefs = preferences;
        if (prefs == null || key == null) return;
        WazePromptCatalog.Prompt prompt = catalog.forText(text);
        String marker = cacheMarker(key);
        if (prompt != null) prefs.edit().putString(marker, prompt.id).apply();
        else if (prefs.contains(marker)) prefs.edit().remove(marker).apply();
    }

    private static String cacheMarker(String key) {
        return "cached-prompt:" + java.util.UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
    }

    public static void rememberFiles(String key, Iterable<String> paths) {
        if (preferences == null || key == null || paths == null) return;
        java.util.Iterator<String> files = paths.iterator();
        if (!files.hasNext()) return;
        String path = files.next();
        // A single announcement split into several byte ranges must not be spoken once per range.
        if (path == null || files.hasNext()) return;
        String text = texts.get(key);
        if (text != null) {
            rememberText(path, text);
            return;
        }
        // A cache hit may predate installation, with no download callback in this process.
        // Match only exact catalogue wording or identifiers. Unknown hashes stay with Waze.
        WazePromptCatalog.Prompt known = catalog.forText(key);
        if (known != null) rememberText(path, key);
        else rememberRecording(path, preferences.getString(cacheMarker(key), key));
    }

    public static void rememberRecording(String path, String key) {
        if (preferences == null || path == null || key == null) return;
        WazePromptCatalog.Prompt prompt = catalog.forRecording(path, key);
        if (prompt != null) recordings.put(path, prompt);
    }

    public static boolean play(Object player, Object sound, Object continuation, String source, int volume) {
        SharedPreferences prefs = preferences;
        if (prefs == null || source == null) return false;
        String text = texts.get(source);
        WazePromptCatalog.Prompt prompt = text == null ? recordings.get(source) : catalog.forText(text);
        if (prompt == null && text == null) prompt = catalog.forRecording(source, source);
        recordUse(prefs, prompt, text == null ? source : null);
        if (!isEnabled() || volume <= 0) return false;
        if (prompt == null && text == null) {
            if (source.endsWith(".exo")) fallbackNotice("Unrecognized cached speech");
            return false;
        }
        WazePromptAudio clip = null;
        String original = text;
        String speech = text;
        if (prompt != null) {
            int mode = WazePromptEditor.savedMode(prefs, prompt);
            if (mode == WazePromptEditor.ORIGINAL) return false;
            if (original == null) original = prompt.effect ? "" : prompt.systemText;
            if (mode == WazePromptEditor.AUDIO) {
                clip = WazePromptAudio.pick(WazePromptAudio.load(app, prefs, prompt.id));
                if (clip == null && original.isEmpty()) return false;
                speech = original;
            } else {
                String phrase = mode == WazePromptEditor.TEXT
                        ? WazePromptPhrases.pick(WazePromptPhrases.load(prefs, prompt.id)) : "";
                speech = prompt.speechText(phrase);
            }
        }
        boolean direction = prompt == null || prompt.group() == WazePromptCatalog.Group.DIRECTIONS;
        WazePlayback.start(app, player, sound, continuation, direction, volume, clip, speech, original,
                prompt == null ? "Navigation speech" : prompt.label);
        return true;
    }

    static void fallbackNotice(String label) {
        SharedPreferences prefs = preferences;
        if (prefs != null && prefs.getBoolean("diagnostics", false)) {
            prefs.edit().putString("last-fallback", label).apply();
        }
    }

    private static void recordUse(SharedPreferences prefs, WazePromptCatalog.Prompt prompt, String path) {
        if (prompt == null || prompt.bundledAsset != null) return;
        if (path != null && !path.isEmpty()) recentRecordings.put(prompt.id, path);
        String marker = OBSERVED + prompt.id;
        if (!prefs.getBoolean(marker, false)) prefs.edit().putBoolean(marker, true).apply();
    }

    private static boolean showUnbundledPrompt(WazePromptCatalog.Prompt prompt) {
        SharedPreferences prefs = preferences;
        return prefs.getBoolean(OBSERVED + prompt.id, false) || customized(prefs, prompt);
    }

    private static boolean customized(SharedPreferences prefs, WazePromptCatalog.Prompt prompt) {
        return prefs.getBoolean(SYSTEM_MODE + prompt.id, false)
                || !customPhrase(prefs, prompt).isEmpty()
                || WazePromptAudio.configured(prefs, prompt.id);
    }

    static String customPhrase(SharedPreferences prefs, WazePromptCatalog.Prompt prompt) {
        return prefs.getString(prompt.id, "");
    }

    static boolean explicitPreset(SharedPreferences prefs, WazePromptCatalog.Prompt prompt) {
        return prefs.getBoolean(SYSTEM_MODE + prompt.id, false);
    }

    static void setSystemTts(SharedPreferences.Editor edit, WazePromptCatalog.Prompt prompt, boolean enabled) {
        if (enabled) edit.putBoolean(SYSTEM_MODE + prompt.id, true);
        else edit.remove(SYSTEM_MODE + prompt.id);
    }

    /** Called by the native Voice & sound row to mount its trailing control. */
    public static View createVoiceSwitch(View row) {
        Switch toggle = new Switch(row.getContext());
        toggle.setContentDescription("System text-to-speech");
        FrameLayout.LayoutParams layout = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.END | Gravity.CENTER_VERTICAL);
        layout.setMarginEnd((int) (16 * row.getResources().getDisplayMetrics().density));
        toggle.setLayoutParams(layout);
        bindVoiceSwitch(toggle);
        row.setOnClickListener(view -> toggle.toggle());
        return toggle;
    }

    static void bindVoiceSwitch(Switch toggle) {
        toggle.setThumbTintList(WazePromptEditor.controlTint(toggle.getContext()));
        toggle.setTrackTintList(WazePromptEditor.trackTint(toggle.getContext()));
        toggle.setChecked(isEnabled());
        toggle.setOnCheckedChangeListener((button, enabled) -> {
            SharedPreferences prefs = preferences;
            if (prefs != null) prefs.edit().putBoolean(ENABLED, enabled).apply();
            if (enabled) WazePlayback.init(app);
            else WazePlayback.stop();
        });
    }

    /** The patch binds these calls to the supported Waze build. */
    static boolean usesImperialUnits() {
        return false;
    }

    static boolean postToNativeThread(Runnable action) {
        return false;
    }

    static String nativePromptPath(String key) {
        return null;
    }

    static void nativePlayTts(String text) {
    }

    static void originalPromptPath(WazePromptCatalog.Prompt prompt, Consumer<String> result) {
        // A downloaded voice pack may say something different from the English MP3 label.
        if (prompt.bundledAsset != null && prompt.bundledAsset.startsWith("res/sound/eng/")) {
            result.accept(null);
            return;
        }
        String key = prompt.nativeKey();
        if (key == null) {
            result.accept(recentRecordings.get(prompt.id));
            return;
        }
        try {
            if (postToNativeThread(() -> {
                String path = null;
                try {
                    path = nativePromptPath(key);
                } catch (RuntimeException | LinkageError ignored) {
                    // Waze might not have a local recording for the selected voice.
                }
                String resolved = path;
                MAIN.post(() -> result.accept(resolved));
            })) return;
        } catch (RuntimeException | LinkageError ignored) {
            // The native engine may be unavailable while starting up.
        }
        result.accept(null);
    }

    /** Ask Waze to synthesize on its own thread. The native player doesn't report playback status. */
    static void previewNativeSpeech(String text, BooleanSupplier isCurrent, Runnable unavailable) {
        try {
            if (postToNativeThread(() -> {
                if (!isCurrent.getAsBoolean()) return;
                try {
                    nativePlayTts(text);
                } catch (RuntimeException | LinkageError error) {
                    MAIN.post(unavailable);
                }
            })) return;
        } catch (RuntimeException | LinkageError ignored) {
            // The native thread may be unavailable while Waze is starting or shutting down.
        }
        unavailable.run();
    }

    public static void bindSettingsRow(View row) {
        row.setOnClickListener(view -> {
            Context context = view.getContext();
            while (context instanceof ContextWrapper) {
                if (context instanceof Activity) {
                    Activity activity = (Activity) context;
                    if (preferences != null && !activity.isFinishing() && !activity.isDestroyed()) showEditor(activity);
                    return;
                }
                Context base = ((ContextWrapper) context).getBaseContext();
                if (base == context) return;
                context = base;
            }
        });
    }

    private static void showEditor(Activity activity) {
        WazePromptCatalog.Units units = usesImperialUnits() ? WazePromptCatalog.Units.IMPERIAL
                : WazePromptCatalog.Units.METRIC;
        List<WazePromptCatalog.Prompt> prompts = new ArrayList<>(catalog.prompts(units, WazeVoicePrompts::showUnbundledPrompt));
        prompts.sort(Comparator.comparing(prompt -> prompt.label, String.CASE_INSENSITIVE_ORDER));
        new WazeAnnouncementScreen(activity, preferences, prompts).show();
    }
}
